import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../views/Layout.vue'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue'), meta: { title: '登录', public: true } },
  {
    path: '/dashboard',
    component: Layout,
    redirect: '/dashboard/overview',
    meta: { title: '管理后台' },
    children: [
      { path: 'overview', name: 'Overview', component: () => import('../views/Dashboard.vue'), meta: { title: '数据概览' } },
      { path: 'users', name: 'Users', component: () => import('../views/UserList.vue'), meta: { title: '用户管理' } },
      { path: 'records', name: 'Records', component: () => import('../views/RecordList.vue'), meta: { title: '账单监控' } }
    ]
  },
  { path: '/', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const LOGIN_KEY = 'adminUser'

router.beforeEach((to, from, next) => {
  const hasLogin = !!localStorage.getItem(LOGIN_KEY)
  if (to.meta.public || to.path === '/login') {
    next()
    return
  }
  // 访问根路径：未登录去登录页，已登录去数据概览
  if (to.path === '/') {
    next({ path: hasLogin ? '/dashboard' : '/login' })
    return
  }
  if (!hasLogin) {
    next({ path: '/login' })
    return
  }
  next()
})

export default router
