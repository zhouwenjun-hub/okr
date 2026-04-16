import Vue from 'vue'
import VueRouter from 'vue-router'
import LoginView from '@/views/LoginView.vue'
import OkrView from '@/views/OkrView.vue'
import AlignmentView from '@/views/AlignmentView.vue'
import DashboardView from '@/views/DashboardView.vue'
import SystemManageView from '@/views/SystemManageView.vue'

Vue.use(VueRouter)

const routes = [
  { path: '/login', name: 'login', component: LoginView, meta: { public: true } },
  { path: '/', redirect: '/okr' },
  { path: '/okr', name: 'okr', component: OkrView },
  { path: '/alignment', name: 'alignment', component: AlignmentView },
  { path: '/dashboard', name: 'dashboard', component: DashboardView },
  { path: '/system', name: 'system', component: SystemManageView, meta: { admin: true } }
]

const router = new VueRouter({
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.public) {
    // 已登录用户访问登录页，跳转主页
    if (token && to.name === 'login') {
      next({ path: '/' })
    } else {
      next()
    }
  } else {
    // 未登录跳转登录页
    if (!token) {
      next({ path: '/login', query: { redirect: to.fullPath } })
    } else if (to.meta.admin) {
      // 管理员页面需要检查权限
      const user = JSON.parse(localStorage.getItem('user') || 'null')
      if (user && user.isAdmin) {
        next()
      } else {
        next({ path: '/okr' })
      }
    } else {
      next()
    }
  }
})

export default router
