//index.js
const app = getApp()
import {
  post,
  get // 假设你的 req.js 里有封装 get 方法
} from '../../utils/req';

const baseUrl = "http://localhost:8080/api"

Page({
  data: {
    // 学校选择相关
    schoolList: [],
    index: null, // picker选中的索引

    phone: '18888888887',
    password: '123456',
    verCode: "",
    cover: "/images/huge.jpg",
    key: "",
    url: baseUrl + "/captcha?key=",
    captcha: "",
  },

  onLoad: function () {
    this.getCaptcha();
    this.getSchoolList(); // 页面加载时获取学校列表
  },

  // 获取学校列表数据
  getSchoolList() {
    var that = this;
    // 这里使用 wx.request 或你封装的 get
    wx.request({
      url: 'http://localhost:8080/api/school', 
      method: 'GET',
      success: (res) => {
        // 对应你后端 R.success 返回的结构：res.data.data
        if (res.data.code == 0 || res.data.code == 200) {
          that.setData({
            schoolList: res.data.data
          })
        }
      }
    })
  },

  // 选择学校时触发
  bindSchoolChange: function (e) {
    this.setData({
      index: e.detail.value
    })
  },

  // 设置图片验证码
  getCaptcha() {
    var key = Math.random()
    this.setData({
      key,
      captcha: this.data.url + key
    })
  },

  // 获取输入手机号 
  usernameInput: function (e) {
    var phone = e.detail.value.trim()
    this.setData({
      phone
    })
  },

  // 获取输入密码 
  passwordInput: function (e) {
    var password = e.detail.value.trim()
    this.setData({
      password
    })
  },

  // 输入验证码
  codeInput(e) {
    var verCode = e.detail.value.trim()
    this.setData({
      verCode
    })
  },

  // 点击图片更新验证码
  changeCaptcha() {
    var key = Math.random()
    this.setData({
      key,
      captcha: this.data.url + key
    })
  },

  // 登录处理
  login: function () {
    var that = this;

    // 校验学校是否选择
    if (this.data.index === null) {
      wx.showToast({
        title: '请选择学校',
        icon: 'none'
      })
      return;
    }

    if (this.data.phone == "" || this.data.password == "") {
      wx.showToast({
        title: '账号或密码不能为空',
        icon: 'none',
        duration: 2000
      })
    } else {
      // 获取当前选中的学校ID
      const selectedSchoolId = this.data.schoolList[this.data.index].id;

      // 发起 POST 请求
      post("/user/login?key=" + this.data.key, { // 建议路径与Controller一致改为/employee
        phone: that.data.phone,
        password: that.data.password,
        verCode: that.data.verCode,
        station_id: selectedSchoolId // 将学校ID传回后端
      }).then((res) => {
        if (res.code == 200 || res.code == 0) {
          wx.showToast({
            title: '登录成功！',
            duration: 2000,
            complete: function () {
              wx.setStorageSync('userinfo', res.data);
              wx.reLaunch({
                url: '/pages/my/my',
              });
            }
          });
        } else {
          wx.showToast({
            title: res.msg || '登录失败，请重新尝试',
            icon: "none"
          })
          this.getCaptcha()
        }
      }).catch((err) => {
        wx.showToast({
          title: '服务器错误！请联系管理员',
          icon: "error"
        })
        this.getCaptcha()
      })
    }
  },

  // 去注册
  goRegister() {
    wx.navigateTo({
      url: '/pages/register/register',
    })
  },

  // 忘记密码
  forget() {
    wx.navigateTo({
      url: '/pages/forget/forget',
    })
  },
})