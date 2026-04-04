import { post } from '../../utils/req';
const baseUrl = "http://localhost:8080/api";

Page({
  data: {
    phone: '',
    newPassword: '',
    confirmPassword: '',
    verCode: '',
    key: '',
    captchaUrl: '',
    
    // 校验提示文字和状态
    newPassTip: '',
    newPassStatus: '', // 'success' 或 'error'
    confirmTip: '',
    confirmStatus: ''
  },

  onLoad() {
    this.getCaptcha();
  },

  getCaptcha() {
    const key = Math.random().toString();
    this.setData({
      key: key,
      captchaUrl: baseUrl + "/captcha?key=" + key
    });
  },

  accountInput(e) { this.setData({ phone: e.detail.value.trim() }) },
  codeInput(e) { this.setData({ verCode: e.detail.value.trim() }) },

  // 新密码实时校验
  newPassInput(e) {
    const val = e.detail.value.trim();
    let tip = '';
    let status = '';

    if (val.length > 0) {
      if (val === '123456') {
        tip = '不能与原默认密码相同';
        status = 'error';
      } else if (val.length < 8) {
        tip = '密码长度不得小于8位';
        status = 'error';
      } else {
        tip = '√';
        status = 'success';
      }
    }
    this.setData({ newPassword: val, newPassTip: tip, newPassStatus: status });
    // 如果确认密码框已经有值，改新密码时也要触发一次对比
    if (this.data.confirmPassword) this.checkConfirm();
  },

  // 确认密码实时校验
  confirmPassInput(e) {
    const val = e.detail.value.trim();
    this.setData({ confirmPassword: val }, () => {
      this.checkConfirm();
    });
  },

  checkConfirm() {
    const { newPassword, confirmPassword } = this.data;
    let tip = '';
    let status = '';

    if (confirmPassword.length > 0) {
      if (confirmPassword !== newPassword) {
        tip = '两次输入的密码不一致';
        status = 'error';
      } else {
        tip = '√';
        status = 'success';
      }
    }
    this.setData({ confirmTip: tip, confirmStatus: status });
  },

  submitChange() {
    const { phone, newPassword, confirmPassword, verCode, newPassStatus, confirmStatus, key } = this.data;

    if (!phone || !verCode) {
      return wx.showToast({ title: '信息填写不完整', icon: 'none' });
    }
    if (newPassStatus !== 'success' || confirmStatus !== 'success') {
      return wx.showToast({ title: '密码格式不正确', icon: 'none' });
    }

    wx.showLoading({ title: '正在提交' });
    post(`/user/resetPassword?key=${key}`, {
      userid:wx.getStorageSync('userinfo').userid,
      newPassword: newPassword,
      verCode: verCode,
      phone:phone
    }).then(res => {
      wx.hideLoading();
      if (res.code == 200 || res.code == 0) {
        wx.showToast({ title: res.msg || '修改成功',
        duration:500
        
    });
    setTimeout(() => {
      if (wx.getStorageSync('userinfo').password === '123456') {
          wx.redirectTo({ url: '/pages/addaddress/addaddress' });
      } else {
          wx.navigateBack();
      }
  }, 500);
            } 
      else {
        wx.showToast({ title: res.msg || '修改失败', icon: 'none' });
        this.getCaptcha();
      }
    });
  }
});