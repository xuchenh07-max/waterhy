import {
  get,
  del
} from '../../utils/req';
import Dialog from '@vant/weapp/dialog/dialog';
import Toast from '@vant/weapp/toast/toast';

Page({
  data: {
    addressList: []
  },

  onLoad() {},
  
  onShow() {
    this.getAddress()
  },

  // 获取当前用户的收货地址
  getAddress() {
    var userinfo = wx.getStorageSync('userinfo')
    
    if (!userinfo || !userinfo.userId) {
      wx.showToast({
        title: '用户信息失效，请重新登录',
        icon: "none",
        duration: 1000,
        complete: () => {
          wx.removeStorageSync('userinfo')
          wx.reLaunch({
            url: '/pages/login/login'
          })
        }
      })
      return
    }
    
    // 调用后端接口，传入用户ID
    get('/address/' + userinfo.userId).then((res) => {
      if (res.code == 200) {
        // 后端已经通过 LEFT JOIN 查询出了 buildingName 和 name
        const addressList = res.data || [];
        
        this.setData({
          addressList: addressList
        })
      } else if (res.code == -1) {
        wx.showToast({
          title: res.msg || '获取地址失败',
          icon: "none",
          duration: 1000,
          complete: () => {
            wx.removeStorageSync('userinfo')
            wx.reLaunch({
              url: '/pages/login/login'
            })
          }
        })
      }
    }).catch((error) => {
      console.error('获取地址列表失败:', error);
      wx.showToast({
        title: '加载失败，请重试',
        icon: "none"
      })
    });
  },

  // 点击地址
  clickItem(e) {
    var address = e.currentTarget.dataset.address

    var pages = getCurrentPages();
    var prevPage = pages[pages.length - 2]; // 上一个页面对象

    if (prevPage) {
      var prevPagePath = prevPage.route; // 上一个页面路径
      console.log("上一个页面路径：", prevPagePath);
      if (prevPagePath == "pages/pay/pay") {
        wx.setStorageSync('selectedAddress', address); // 存储用户选择的地址到本地缓存
        wx.navigateBack()
      }
    } else {
      console.log("当前页面为首个页面");
    }
  },
  
  // 删除
  delete(e) {
    var item = e.currentTarget.dataset.item
    var addressid = item.addressid
    
    Dialog.confirm({
      title: '确认删除该收货地址吗',
    }).then(() => {
      // 发请求删除数据
      del("/address/" + addressid).then((res) => {
        if (res.code == 200) {
          Toast.success('删除成功');
          this.getAddress()
        } else {
          Toast.fail(res.msg || '删除失败，请联系管理员');
        }
      }).catch((err) => {
        console.error('删除地址失败:', err);
        wx.showToast({
          title: '删除失败，请联系管理员',
          icon: "none",
          duration: 500
        })
      })
    }).catch(() => {
      // 用户取消删除，啥也不干
    });
  },
  
  // 编辑
  edit(e) {
    var item = e.currentTarget.dataset.item
    wx.navigateTo({
      url: '/pages/addrsetting/addrsetting?item=' + JSON.stringify(item),
    })
  },
  
  // 添加地址
  addAddress() {
    wx.navigateTo({
      url: '/pages/addaddress/addaddress',
    })
  },
})
