import { createRouter, createWebHistory } from 'vue-router'
import { useUser } from '../store/user'
import type { NavigationGuardNext, RouteLocationNormalized } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue')
  },
  {
    path: '/attractions',
    name: 'Attractions',
    component: () => import('../views/Attractions.vue')
  },
  {
    path: '/hotels',
    name: 'Hotels',
    component: () => import('../views/Hotels.vue')
  },
  {
    path: '/announcements',
    name: 'Announcements',
    component: () => import('../views/Announcements.vue')
  },
  {
    path: '/bookings',
    name: 'Bookings',
    component: () => import('../views/Bookings.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { hideNav: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { hideNav: true }
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../views/Admin.vue'),
    meta: { hideNav: true, requiresAdmin: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('../views/NotFound.vue'),
    meta: { hideNav: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to: RouteLocationNormalized, from: RouteLocationNormalized, next: NavigationGuardNext) => {
  const { user } = useUser()
  const isAuthenticated = !!user.value
  const isAdmin = user.value?.type === 'admin'
  const previewFlag = (to.query?.preview as string) === '1'
  
  if (previewFlag) {
    try {
      sessionStorage.setItem('frontendPreview', '1')
    } catch {}
  }
  if (to.path.startsWith('/admin') || to.path === '/login' || to.path === '/register') {
    try {
      sessionStorage.removeItem('frontendPreview')
    } catch {}
  }
  // const inPreview = typeof window !== 'undefined' && sessionStorage.getItem('frontendPreview') === '1'

  // Redirect if already logged in
  if (['/login', '/register'].includes(to.path) && isAuthenticated) {
    return next(isAdmin ? '/admin' : '/')
  }

  // Allow admin to browse frontend normally

  if (to.meta.requiresAdmin && !isAdmin) {
    next({ path: '/login', query: { msg: '无权访问', type: 'error' } })
  } else if (to.meta.requiresAuth && !isAuthenticated) {
    next({ path: '/login', query: { msg: '请先登录', type: 'warning' } })
  } else {
    next()
  }
})

export default router
