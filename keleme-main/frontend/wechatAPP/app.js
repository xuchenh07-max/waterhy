// app.js
App({
  onLaunch() {
    var userinfo = wx.getStorageSync('userinfo') || {}
    this.globalData.userinfo = userinfo;
  },
  globalData: {
    userinfo: {},
    schoolList:[],
    selectedSchoolIndex:0,
    userinfo:null,
    jingweidu: {
      weidu: "",
      jingdu: ""
    },
    orderParam: {},
  }
})