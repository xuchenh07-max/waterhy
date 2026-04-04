Page({
  data: {
    status: 0, // 0-待配送, 1-配送中, 2-已完成
    recycleRooms: "",
    // 1. 待配送模拟数据
    pendingList: [
      { id: 1, buildingName: '11号楼', rooms: '302 305 401 408 502 506 601 603 607' },
      { id: 2, buildingName: '15号楼', rooms: '101 105 202 210 305' },
      { id: 3, buildingName: '8号楼', rooms: '201 202 203 204' }
    ],
    // 2. 配送中：房间对象数组
    currentBatch: {
      buildingName: '11号楼',
      roomList: [
        { name: '302', state: 0 }, { name: '305', state: 0 }, { name: '401', state: 0 },
        { name: '408', state: 0 }, { name: '502', state: 0 }, { name: '506', state: 0 },
        { name: '601', state: 0 }, { name: '603', state: 0 }, { name: '607', state: 0 }
      ]
    },
    // 3. 已完成模拟数据
    doneList: [
      { id: 101, buildingName: '8号楼', rooms: '201 202 305 401', fee: '12.00', finishTime: '14:20' },
      { id: 102, buildingName: '3号楼', rooms: '101 105 202', fee: '8.50', finishTime: '13:10' },
      { id: 103, buildingName: '12号楼', rooms: '501 502 603 607', fee: '15.00', finishTime: '10:45' },
      { id: 104, buildingName: '1号楼', rooms: '202 205', fee: '6.00', finishTime: '昨天' }
    ]
  },

  onShow() {
    // 动态同步底部 TabBar 选中状态 (核心修复)
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      const tabBar = this.getTabBar();
      tabBar.updateList(); 
      const list = tabBar.data.list;
      // 这里的路径必须与 app.json 一致
      const index = list.findIndex(item => item.pagePath === '/pages/ticket/ticket');
      if (index > -1) {
        tabBar.setData({ selected: index });
      }
    }
  },

  // 房间点击变色逻辑
  toggleRoomStatus(e) {
    const idx = e.currentTarget.dataset.index;
    let rooms = this.data.currentBatch.roomList;
    // 0:黑色 -> 1:绿色 -> 2:黄色 -> 0:黑色
    rooms[idx].state = (rooms[idx].state + 1) % 3;
    this.setData({ 'currentBatch.roomList': rooms });
  },

  changeStatus(e) {
    this.setData({ status: parseInt(e.currentTarget.dataset.id) });
  },

  toStart() {
    this.setData({ status: 1 });
    wx.showToast({ title: '任务已启动', icon: 'none' });
  },

  inputEmptyRooms(e) {
    this.setData({ recycleRooms: e.detail.value });
  },

  toFinish() {
    this.setData({ status: 2 });
    wx.showToast({ title: '已送达完成', icon: 'success' });
  }
});