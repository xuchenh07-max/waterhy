const app = getApp();
import {
  get,
  post
} from '../../utils/req';

Page({
  data: {
    // 1. 保留经纬度字段防止后端实体类报错，但默认设为 0
    latitude: 0,
    longitude: 0,
    username: '', // 收货人
    phone: '', // 手机号
    address: "", // 校区/楼栋 (原地图选点名称)
    detailAddress: "", // 详细地址/寝室号
    stationList: [], 
  },

  onLoad(options) {
    // 已注释定位逻辑，改为纯手动输入
    // this.getLocation()
  },

  onShow() {
    // 如果你的系统不需要根据距离过滤水站，建议也注释掉
    // this.getStation()
  },

  // --- 手动输入触发函数 ---

  // 收货人姓名
  nameChange(event) {
    this.setData({
      username: event.detail.trim()
    });
  },

  // 手机号（仅限数字）
  phoneChange(event) {
    const inputValue = event.detail.trim();
    const filteredValue = inputValue.replace(/\D/g, ''); 
    this.setData({
      phone: filteredValue
    });
  },

  // 校区楼栋输入 (替代原来的地图选择)
  addressChange(event) {
    this.setData({
      address: event.detail.trim()
    });
  },

  // 详细地址/寝室号输入
  detailChange(event) {
    this.setData({
      detailAddress: event.detail.trim()
    });
  },

  // --- 提交逻辑 ---

  submitForm() {
    var userinfo = wx.getStorageSync('userinfo') || ""
    
    // 构造提交给后端的参数
    var params = {
      username: this.data.username,
      phone: this.data.phone,
      // 核心：拼接成配送员看得懂的校园地址
      detailaddress: this.data.address + " " + this.data.detailAddress,
      // 传 0 字符串，确保后端字段非空校验能通过
      weidu: "0",
      jingdu: "0",
      address_userid: userinfo.userid
    }

    if (this.validateForm()) {
      // 执行提交操作
      // 注意：根据你之前的报错，如果 post 路径带问号有问题，请确保这里路径正确
      post('/address', params).then((res) => {
        if (res.code == 200) {
          wx.showToast({
            title: '地址保存成功！',
            icon: "success",
            duration: 1000,
          })
          // 延迟返回，让用户看到提示
          setTimeout(() => {
            wx.navigateBack()
          }, 1000)
        } else {
          wx.showToast({
            title: res.msg || '保存失败',
            icon: 'none'
          })
        }
      }).catch((error) => {
        console.error("添加地址请求失败：", error);
      });
    }
  },

  // 基础校验
  validateForm() {
    const { username, phone, address, detailAddress } = this.data;
    if (!username || !phone || !address || !detailAddress) {
      wx.showToast({
        title: '请填写完整信息',
        icon: 'none'
      });
      return false;
    }
    if (username.length < 2) {
      wx.showToast({ title: '姓名太短啦', icon: "none" });
      return false;
    }
    const phonePattern = /^1[3456789]\d{9}$/;
    if (!phonePattern.test(phone)) {
      wx.showToast({ title: '手机号格式错误', icon: 'none' });
      return false;
    }
    return true;
  },

  // --- 彻底废弃地图相关方法 (保留空壳防止报错) ---
  chooseAddress() {},
  getLocation() {},
  calculateDistance() { return 0; },
  toRadians() { return 0; }
})