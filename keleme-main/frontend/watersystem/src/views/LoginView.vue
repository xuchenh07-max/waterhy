<template>
  <div class="login-container">
    <div
      style="width: 400px; height: 400px; margin: 150px auto; background-color:#fff;opacity: 0.8;box-shadow: rgba(222, 229, 236, 0.2) 0px 8px 24px; border-radius: 10px;">
      <div
        style="widows: 100%; height: 100px; font-size: 30px; line-height: 100px; text-align: center; color: #7f7f7f;">
        渴了么</div>
      <div style="margin-top: 25px; text-align: center; height: 320px;">
        <el-form :model="user">
          <el-form-item>
            <el-input v-model.trim="user.phone" prefix-icon="el-icon-user-solid" style="width: 80%;"
              placeholder="请输入手机号"></el-input>
          </el-form-item>
          <el-form-item>
            <el-input v-model.trim="user.password" prefix-icon="el-icon-lock" show-password style="width: 80%;"
              placeholder="请输入密码"></el-input>
          </el-form-item>
          <el-form-item>
            <div style="display: flex; justify-content: center;">
              <el-input v-model.trim="user.verCode" prefix-icon="el-icon-folder-checked"
                style="width: 42%;margin-right: 10px;" placeholder="请输入验证码">
              </el-input>
              <img :src="captchaUrl" @click="clickImg()" width="140px" height="33px" />
            </div>
          </el-form-item>
          <el-form-item>
            <el-button style="width: 80%; margin-top: 10px;" type="primary"
              v-loading.fullscreen.lock="fullscreenLoading" @click="login()">登录</el-button>
            <el-link :underline="false" href="http://localhost:7070/register" style="width: 30%; margin-top: 10px;
                        margin-left: 50%;" type="primary">没有账户?去注册</el-link>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
import request from '@/utils/request';

export default {
  data() {
    return {
      user: {
        phone: '18888888888',
        password: '123456',
        verCode: '',
        station_id: null,
        role: null  // 添加 role 字段
      },
      key: '',
      captchaUrl: '',
      fullscreenLoading: false
    }
  },
  mounted() {
    this.key = Math.random();
    this.captchaUrl = 'http://localhost:8080/api/captcha?key=' + this.key;
  },
  methods: {
    login() {
      // 定义管理员账号列表
      const adminPhones = ['18888888888', '18888888887'];
      // 定义负责人账号列表（根据实际需求配置）
      const bossPhones = ['13999999999', '13888888888'];  // 负责人手机号示例

      // 根据手机号自动设置角色
      if (adminPhones.includes(this.user.phone)) {
        this.user.role = 'ROLE_ADMIN';
        this.user.station_id = 0;
      } else if (bossPhones.includes(this.user.phone)) {
        this.user.role = 'ROLE_BOSS';  // 👈 设置为负责人角色
        this.user.station_id = 1;  // 根据实际站点ID设置
      } else {
        this.user.role = 'ROLE_STUDENT';
        // 学生不需要 station_id，或者设置为空
      }

      // 发送登录请求
      request.post('/user/login?key=' + this.key, this.user).then(res => {
        if (res.code === '200') {
          const loading = this.$loading({
            lock: true,
            text: 'Loading',
            spinner: 'el-icon-loading',
            background: 'rgba(0, 0, 0, 0.7)'
          });
          setTimeout(() => {
            loading.close();
            this.$message.success('登录成功');
            localStorage.setItem('user', JSON.stringify(res.data));

            // 根据角色跳转到不同页面
            if (res.data.role === 'ROLE_ADMIN') {
              this.$router.push('/');  // 管理员页面
            } else if (res.data.role === 'ROLE_BOSS') {
              this.$router.push('/boss');   // 负责人页面
            } else {
              this.$router.push('/');       // 学生页面
            }
          }, 1200);
        } else {
          this.$message.error(res.msg);
          this.clickImg();
          this.user.verCode = '';
        }
      }).catch(() => {        // 用 _ 代替 error
        this.$message.error('登录失败，请重试');
        this.clickImg();
        this.user.verCode = '';
      });
    },
    clickImg() {
      this.key = Math.random();
      this.captchaUrl = 'http://localhost:8080/api/captcha?key=' + this.key;
    },
  }
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  overflow: hidden;
  background-image: url("@/assets/login-background.jpg");
  background-size: cover;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>