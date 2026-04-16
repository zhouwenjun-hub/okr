import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'
import './assets/styles/global.css'

Vue.config.productionTip = false

// 应用启动时恢复会话
const token = localStorage.getItem('token')
if (token) {
  store.dispatch('auth/fetchMe').catch(() => {
    store.dispatch('auth/logout')
  })
  // 基础数据：用户列表、部门列表（不依赖周期）
  store.dispatch('user/loadUsers')
  store.dispatch('department/loadDepartments')
  // 加载周期相关数据
  store.dispatch('okr/loadPeriods').then(() => {
    const periodId = store.getters['okr/currentPeriodId']
    const user = store.getters['auth/currentUser']
    if (periodId && user) {
      store.dispatch('okr/loadUserOkr', { userId: user.id, periodId })
      store.dispatch('comment/loadUserComments', { userId: user.id, periodId })
    }
  })
}

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')
