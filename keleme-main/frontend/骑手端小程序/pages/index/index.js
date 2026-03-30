const app = getApp()
const request = require('../../utils/request');

Page({
  data: {
    active: 0,
    showRecycleDialog: false,
    recycleCount: 0,
    currentOrder: null,
    orderList: [],
    waiting: [],
    delivering: [],
    completed: []
  },

  onLoad() {
    this.getAllOrder();
  },

  onShow() {
    this.getAllOrder();
  },

  getAllOrder() {
    request.get("/order").then((res) => {
      if (!res.data) return;
      var orderList = res.data.filter((item) => {
        return item.statu === 2 || item.statu === 3 || item.statu === 4;
      }).map((item) => {
        item.money = item.money ? item.money.toFixed(2).toString() : "0.00";
        return item;
      }).reverse();

      this.setData({
        orderList,
        waiting: orderList.filter((order) => order.statu === 2),
        delivering: orderList.filter((order) => order.statu === 3),
        completed: orderList.filter((order) => order.statu === 4)
      });
    }).catch((err) => console.log(err));
  },

  beginSend(e) {
    var order = e.currentTarget.dataset.order;
    wx.showModal({
      title: '开始配送',
      content: '确定要开始配送吗？',
      success: (res) => {
        if (res.confirm) {
          request.post("/order", { orderid: order.orderid, statu: order.statu }).then((res) => {
            if (res.code == 200) {
              wx.showToast({ title: '已接单', icon: "success" });
              this.getAllOrder();
            }
          });
        }
      }
    });
  },

  isSend(e) {
    console.log("触发送达按钮", e.currentTarget.dataset.order);
    this.setData({
      currentOrder: e.currentTarget.dataset.order,
      showRecycleDialog: true,
      recycleCount: 0
    });
  },

  onRecycleChange(event) {
    this.setData({ recycleCount: event.detail });
  },

  onDialogClose() {
    this.setData({ showRecycleDialog: false });
  },

  confirmSendDone() {
    const { currentOrder, recycleCount } = this.data;
    wx.showLoading({ title: '提交中' });
    request.post("/order", {
      orderid: currentOrder.orderid,
      statu: currentOrder.statu, // 后端逻辑会自动 +1 变为 4
      remark: (currentOrder.remark || "") + " [回收空桶:" + recycleCount + "个]"
    }).then((res) => {
      wx.hideLoading();
      if (res.code == 200) {
        wx.showToast({ title: '送达成功', icon: "success" });
        this.getAllOrder();
      }
    }).catch((err) => {
      wx.hideLoading();
      console.log(err);
    });
  },

  clickOrder(e) {
    wx.navigateTo({ url: '/pages/orderdetail/orderdetail?orderNo=' + e.currentTarget.dataset.orderno });
  },

  tagChange(event) {
    this.setData({ active: event.detail.name });
  }
})