import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    // 初始值：优先从本地存储读取，防止 F5 刷新后数据丢失
    loginUser: JSON.parse(localStorage.getItem('user') || 'null'),
    currentSchoolId: localStorage.getItem('selected_school_id') || ''
  },
  mutations: {
    // 【核心】所有的数据清洗、转换逻辑都写在这里
    SET_LOGIN_USER(state, rawData) {
      if (!rawData) {
        state.loginUser = null;
        localStorage.removeItem('user');
        return;
      }

      // --- 在这里进行你的 JS 数据处理 ---
      const processedData = {
        ...rawData,
        // 比如后端给的是，你统一处理成页面用的 station_id
        station_id: rawData.station_id,
        // 甚至可以增加一些处理好的布尔值或格式化时间
        //is_admin: rawData.role === 'ROLE_ADMIN',
        login_at: new Date().toLocaleDateString()
      };

      // 更新状态
      state.loginUser = processedData;
      // 同步到本地存储
      localStorage.setItem('user', JSON.stringify(processedData));
   
   },
   
      SET_CURRENT_SCHOOL(state, schoolId) {
        state.currentSchoolId = schoolId;
        localStorage.setItem('selected_school_id', schoolId);
      }
    }
  
})