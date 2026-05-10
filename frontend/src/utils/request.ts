import axios from 'axios'
import router from '../router'

const service = axios.create({
  baseURL: '/api', // Proxy in Nginx will handle this
  timeout: 5000
})

service.interceptors.request.use(
  config => {
    // Add auth headers
    const userStr = localStorage.getItem('user')
    if (userStr) {
      try {
        const user = JSON.parse(userStr)
        if (user.id) {
          config.headers['X-User-Id'] = user.id
          config.headers['X-User-Role'] = user.role || user.type || 'user'
        }
      } catch (e) {
        console.error('Error parsing user from localStorage', e)
      }
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

service.interceptors.response.use(
  response => {
    return response.data
  },
  error => {
    try {
      const status = error?.response?.status
      const data = error?.response?.data
      const reqUrl = error?.config?.url || ''
      if (!data || typeof data !== 'string') {
        let msg = ''
        switch (status) {
          case 400: msg = '请求不合法'; break
          case 401: msg = '未授权，请先登录'; break
          case 403: msg = '无权限执行该操作'; break
          case 404: msg = '资源不存在'; break
          case 500: msg = '服务器错误，请稍后重试'; break
          default: msg = '请求失败，请稍后重试'; break
        }
        if (!error.response) error.response = {}
        error.response.data = msg
      }
      if (status === 401) {
        try {
          const current = router.currentRoute.value?.path
          const isLoginRoute = current === '/login'
          const isAuthLoginReq = typeof reqUrl === 'string' && reqUrl.includes('/auth/login')
          if (!isLoginRoute && !isAuthLoginReq) {
            localStorage.removeItem('user')
            router.replace({ path: '/login', query: { msg: (error.response.data || '未授权，请先登录'), type: 'warning' } })
          }
        } catch {}
      }
    } catch (e) {
      // ignore
    }
    console.error('Request Error:', error)
    return Promise.reject(error)
  }
)

export default service
