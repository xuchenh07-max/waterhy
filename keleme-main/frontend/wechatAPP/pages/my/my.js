import Dialog from '@vant/weapp/dialog/dialog';

// 定义后端接口基础路径（根据你 login.js 中的配置保持一致）
const baseUrl = "http://localhost:8080/api"

Page({
  data: {
    jifen: 100,
    redpacket: 3,
    money: 80,
    haveUserInfo: false,
    userinfo: {}
  },

  onLoad(options) {},

  onShow() {
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      const tabBar = this.getTabBar();
      tabBar.updateList(); 
      const list = tabBar.data.list;
      // 注意这里对应 my
      const index = list.findIndex(item => item.pagePath === '/pages/my/my');
      if (index > -1) {
        tabBar.setData({ selected: index });
      }
    }
    var userinfo = wx.getStorageSync('userinfo')
    if (userinfo) {
      // --- 核心修改：拼接后端文件访问地址 ---
      // 假设你的后端访问文件的接口是 /files/文件名
      if (userinfo.avatar && !userinfo.avatar.startsWith('http')) {
        userinfo.avatar = baseUrl + "/files/" + userinfo.avatar;
      }
      // ------------------------------------

      this.setData({
        userinfo,
        haveUserInfo: true,
      })
    }
  },

  // 登录
  login() {
    wx.navigateTo({
      url: '/pages/login/login',
    })
  },

  // 查看头像
  previewImage(e) {
    var url = this.data.userinfo.avatar
    if (!url) return;
    wx.previewImage({
      current: url,
      urls: [url]
    })
  },

  // 后续方法保持不变...
  payBack() {
    var money = this.data.money
    Dialog.confirm({
        title: '已获得奖励',
        message: `￥${money}元`,
        confirmButtonText: '去提现',
        cancelButtonText: '确定'
      })
      .then(() => {})
      .catch(() => {});
  },

  jifen() {
    var jifen = this.data.jifen
    wx.showModal({
      title: '积分',
      content: `已获得${jifen}积分`,
      cancelText: '确定',
      confirmText: '前往商城',
      complete: (res) => {
        if (res.confirm) {
          wx.navigateTo({
            url: '/pages/shopmall/shopmall',
          })
        }
      }
    })
  },

  redpacket() {},

  goSetting() {
    wx.navigateTo({
      url: '/pages/setting/setting',
    })
  },

  contact() {},

  clearInfo() {
    try {
      wx.removeStorageSync("userinfo");
      wx.showToast({
        title: '已清除！',
        icon: "none"
      })
      this.setData({
        haveUserInfo: false
      })
    } catch (error) {
      console.error("清除信息失败：", error);
    }
  },

  lottery() {
    wx.navigateTo({
      url: '/pages/lottery/lottery',
    })
  },
})