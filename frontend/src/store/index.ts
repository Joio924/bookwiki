import { createStore } from 'vuex'

// 使用 sessionStorage 保存登录用户信息，页面刷新后不丢失
declare let SessionStorage: any;
const USER = 'USER';

export default createStore({
  state: {
    user: SessionStorage.get(USER) || {}
  },
  getters: {
  },
  mutations: {
    setUser(state, user) {
      state.user = user;
      // 保存到sessionStorage中
      SessionStorage.set(USER, user);
    }
  },
  actions: {
  },
  modules: {
  }
})
