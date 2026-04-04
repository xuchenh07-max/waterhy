const app = getApp();
import { post, get } from '../../utils/req';

Page({
  data: {
    buildingName: "",      // 选中的楼宇名称
    detailAddress: "",     // 详细地址/寝室号
    
    // 楼宇列表相关
    buildingList: [],      // 从后端获取的楼宇列表
    buildingNames: [],     // 用于picker显示的楼宇名称数组
    currentBuildingIndex: -1, // 当前选中的楼宇索引
    schoolId: null,        // 学校ID
    userId: null           // 用户ID
  },

  onLoad() {
    // 页面加载时获取用户信息和楼宇列表
    this.loadUserInfoAndBuildings();
  },

  // 加载用户信息和楼宇列表
  loadUserInfoAndBuildings() {
    const userinfo = wx.getStorageSync('userinfo');
    
    if (!userinfo) {
      console.error('错误：用户信息为空');
      wx.showToast({
        title: '用户信息失效，请重新登录',
        icon: 'none'
      });
      setTimeout(() => {
        wx.reLaunch({
          url: '/pages/login/login'
        });
      }, 1500);
      return;
    }

    // 检查是否有schoolId和userid
    if (!userinfo.schoolId) {
      console.error('错误：用户没有schoolId');
      wx.showToast({
        title: '用户信息不完整',
        icon: 'none'
      });
      return;
    }

    if (!userinfo.userId) {
      console.error('错误：用户没有userId');
      wx.showToast({
        title: '用户信息不完整',
        icon: 'none'
      });
      return;
    }

    this.setData({
      schoolId: userinfo.schoolId,
      userId: userinfo.userId
    });

    // 获取该学校的楼宇列表
    this.loadBuildingList(userinfo.schoolId);
  },

  // 从后端获取楼宇列表
  loadBuildingList(schoolId) {
    wx.showLoading({ title: '加载中...' });
    
    get(`/building/bySchool/${schoolId}`).then((res) => {
      wx.hideLoading();
      
      // 修复：使用 == 而不是 ===，因为后端返回的是字符串 "200"
      if (res.code == 200 && res.data && res.data.length > 0) {
        // 提取楼宇名称用于picker显示
        const buildingNames = res.data.map(item => {
          return item.buildingName;
        });
        
        this.setData({
          buildingList: res.data,
          buildingNames: buildingNames
        }, () => {
          console.log('楼宇列表加载成功:', this.data.buildingList);
        });
        
      } else {
        console.warn('数据无效或为空');
        console.warn('code:', res.code);
        console.warn('code类型:', typeof res.code);
        console.warn('data:', res.data);
        wx.showToast({
          title: '暂无楼宇信息',
          icon: 'none'
        });
      }
    }).catch((error) => {
      wx.hideLoading();
      console.error('获取楼宇列表失败:', error);
      console.error('错误详情:', JSON.stringify(error));
      wx.showToast({
        title: '加载楼宇失败',
        icon: 'none'
      });
    });
  },

  // 楼宇选择器变化
  onBuildingChange(event) {
    const index = event.detail.value;
    
    this.setData({
      currentBuildingIndex: index,
      buildingName: this.data.buildingNames[index]
    }, () => {
      console.log('选中楼宇:', this.data.buildingName);
    });
  },

  // 详细地址/寝室号输入
  detailChange(event) {
    const inputValue = event.detail.value.trim();
    
    this.setData({
      detailAddress: inputValue
    }, () => {
      console.log('寝室号:', this.data.detailAddress);
    });
  },

  // --- 提交逻辑 ---
  submitForm() {
    // 获取本地缓存的用户信息
    const userinfo = wx.getStorageSync('userinfo');
    
    if (!userinfo) {
      console.error('错误：用户信息为空');
      wx.showToast({
        title: '用户信息失效，请重新登录',
        icon: 'none'
      });
      return;
    }

    // 获取选中的楼宇ID（注意：Building实体类的主键字段是 id）
    const selectedBuilding = this.data.buildingList[this.data.currentBuildingIndex];
    const buildingId = selectedBuilding ? selectedBuilding.id : null;
    
    console.log('准备提交地址信息...');
    console.log('userId:', this.data.userId);
    console.log('buildingId:', buildingId);
    console.log('roomNumber:', this.data.detailAddress);

    // 构造提交给后端的参数 - Address表需要（使用下划线命名与数据库字段一致）
    const params = {
      address_userid: this.data.userId,              // 用户ID（对应 address 表的 address_userid）
      building_id: buildingId,                       // 楼宇ID（对应 address 表的 building_id）
      room_number: this.data.detailAddress,          // 房间号/寝室号（对应 address 表的 room_number）
      isdefault: "0"                                 // 设为默认地址
    };
    
    console.log('提交参数:', params);

    if (this.validateForm()) {
      wx.showLoading({ title: '提交中...' });
      
      // 调用 Address 接口（不再是 userProfile）
      post('/address', params).then((res) => {
        console.log('提交响应:', res);
        wx.hideLoading();
        
        if (res.code == 200) {
          wx.showToast({
            title: '地址保存成功！',
            icon: "success",
            duration: 1000,
          });

          // 延迟执行跳转，确保用户看清 Toast 提示
          setTimeout(() => {
            // 角色判断跳转
            if (userinfo.role === 'ROLE_CONSUMER') {
              // 消费者跳转到首页 (如果首页是 TabBar 页面，reLaunch 最稳妥)
              wx.reLaunch({
                url: '/pages/index/index'
              });
            } else {
              // 其他角色返回上一层
              wx.reLaunch({
                url: '/pages/my/my'
              });
            }
          }, 1000);

        } else {
          console.error('提交失败:', res.msg);
          wx.showToast({
            title: res.msg || '保存失败',
            icon: 'none'
          });
        }
      }).catch((error) => {
        wx.hideLoading();
        console.error("添加地址请求失败：", error);
        console.error("错误详情:", JSON.stringify(error));
        wx.showToast({
          title: '服务器错误',
          icon: 'none'
        });
      });
    }
  },

  // 基础校验：只校验必填的地址项
  validateForm() {
    const { buildingName, detailAddress, currentBuildingIndex } = this.data;
    
    if (currentBuildingIndex === -1) {
      wx.showToast({ title: '请选择校区楼栋', icon: 'none' });
      return false;
    }
    
    if (!detailAddress || detailAddress.trim() === '') {
      wx.showToast({ title: '请填写寝室号', icon: 'none' });
      return false;
    }
    
    return true;
  }
})
