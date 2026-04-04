const app = getApp()
import { post } from '../../utils/req';

// 确保这里的端口和你的 IDEA 后端配置一致
const baseUrl = "http://localhost:8080/api"

Page({
  data: {
    // 默认选中学生角色，值与数据库 role 字段对应
    currentRole: 'ROLE_CONSUMER', 
    schoolList: [],
    index: null,
    account: '',    
    password: '',
    verCode: "",
    key: "",       
    captcha: "",   
  },

  onLoad: function () {
    this.getCaptcha();
    this.getSchoolList();
  },

  // 切换角色 Tab
  switchRole(e) {
    const role = e.currentTarget.dataset.role;
    if (this.data.currentRole === role) return;
    this.setData({
      currentRole: role,
      password: '',
      verCode: '',
      account: '',
      index: null 
    });
    this.getCaptcha(); 
  },

  // 生成验证码
  getCaptcha() {
    const key = Math.random().toString();
    this.setData({
      key: key,
      captcha: baseUrl + "/captcha?key=" + key 
    })
  },

  changeCaptcha() { this.getCaptcha(); },

  // 加载学校列表
  getSchoolList() {
    wx.request({
      url: baseUrl + '/school',
      method: 'GET',
      success: (res) => {
        if (res.data.code == 200 || res.data.code == 0) {
          this.setData({ schoolList: res.data.data })
        }
      }
    })
  },

  // 选择学校
  bindSchoolChange: function (e) {
    this.setData({ index: e.detail.value })
  },

  // 账号输入（学号/手机号）
  accountInput: function (e) {
    this.setData({ account: e.detail.value.trim() })
  },

  passwordInput: function (e) {
    this.setData({ password: e.detail.value.trim() })
  },

  codeInput(e) {
    this.setData({ verCode: e.detail.value.trim() })
  },

  // 登录逻辑
  login: function () {
    const { currentRole, index, account, password, verCode, schoolList, key } = this.data;

    // 1. 公共校验：验证码
    if (!verCode) {
      return wx.showToast({ title: '请输入验证码', icon: 'none' });
    }

    // 2. 分角色精准校验与提示
    if (currentRole === 'ROLE_CONSUMER') {
      if (index === null) {
        return wx.showToast({ title: '请选择我学校', icon: 'none' });
      }
      if (!account || !password) {
        return wx.showToast({ title: '学号或密码不能为空', icon: 'none' });
      }
    } else {
      // ROLE_BOSS 校验
      if (!account || !password) {
        return wx.showToast({ title: '手机号或密码不能为空', icon: 'none' });
      }
    }

    // 3. 准备请求参数
    let loginParams = {
      password: password,
      verCode: verCode,
      role: currentRole // 将角色传给后端
    };

    if (currentRole === 'ROLE_CONSUMER') {
      loginParams.studentNum = account;
      loginParams.schoolId = schoolList[index].id;
    } else {
      loginParams.phone = account;
      // 负责人登录不带 school_id
    }

// 4. 发起请求
post("/user/login?key=" + key, loginParams).then((res) => {
  wx.hideLoading();
  if (res.code == 200 || res.code == 0) {
    wx.showToast({ title: '登录成功', icon: 'success' });
    
    // 存储用户信息
    wx.setStorageSync('userinfo', res.data);
    const user = res.data;

    // --- 核心跳转逻辑开始 ---
    if (currentRole === 'ROLE_CONSUMER') {
      if (res.data.password === '123456'){
        wx.showModal({
          title: '温馨提示',
          content: '检测到您是首次登录，请先修改初始密码并完善配送信息',
          showCancel: false,
          success: function (res) {           
             wx.reLaunch({
              url: '/pages/resetpassword/resetpassword' // 跳转到“初始设置”页面
            });
          }
        });
      } else {
        wx.reLaunch({ url: '/pages/my/my' }); // 正常登录去个人中心
      }
    } else {
      // ROLE_BOSS 直接进入管理后台，不强制判断首次登录
      wx.reLaunch({ url: '/pages/boss/adminindex/adminindex' });//该页面还没写
    }
    // --- 核心跳转逻辑结束 ---

  } else {
    wx.showToast({ title: res.msg || '登录失败', icon: "none" });
    this.changeCaptcha(); 
  }
}).catch(() => {
  wx.hideLoading();
  wx.showToast({ title: '服务器连接失败', icon: "error" });
})
  },

  forget() {
    const msg = this.data.currentRole === 'ROLE_CONSUMER' ? '请联系所属学校管理员重置' : '请联系系统管理员重置';
    wx.showModal({ title: '提示', content: msg, showCancel: false });
  }
})