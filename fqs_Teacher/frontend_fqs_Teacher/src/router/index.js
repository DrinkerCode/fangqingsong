import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../views/Layout.vue'
import StudentList from '../views/StudentList.vue'
import StudentDetail from '../views/StudentDetail.vue'
import TeacherLogin from '../views/TeacherLogin.vue'
import TeacherRegister from '../views/TeacherRegister.vue'
import WarningList from '../views/WarningList.vue'
import BlessingList from '../views/BlessingList.vue'
import SignInList from '../views/SignInList.vue'
import { checkAuth } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'TeacherLogin',
    component: TeacherLogin,
    meta: { requiresAuth: false }
  },
  {
    path: '/register',
    name: 'TeacherRegister',
    component: TeacherRegister,
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: Layout,
    redirect: '/students',
    meta: { requiresAuth: true },
    children: [
      {
        path: '/students',
        name: 'StudentList',
        component: StudentList
      },
      {
        path: '/student/:id',
        name: 'StudentDetail',
        component: StudentDetail
      },
      {
        path: '/students/warnings',
        name: 'WarningList',
        component: WarningList
      },
      {
        path: '/students/blessings',
        name: 'BlessingList',
        component: BlessingList
      },
      {
        path: '/students/signins',
        name: 'SignInList',
        component: SignInList
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：检查登录状态
router.beforeEach((to, from, next) => {
  const isAuthenticated = checkAuth()
  
  if (to.meta.requiresAuth && !isAuthenticated) {
    // 需要登录但未登录，跳转到登录页
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && isAuthenticated) {
    // 已登录但访问登录/注册页，跳转到首页
    next('/students')
  } else {
    next()
  }
})

export default router
