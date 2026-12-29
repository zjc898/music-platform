import axios from 'axios'
import { notify } from '../utils/notify'

const service = axios.create({
  baseURL: '/api',
  timeout: 20000
})

service.interceptors.request.use((config) => {
  const token = localStorage.getItem('mp_token')
  if (token) {
    config.headers = config.headers || {}
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && typeof res.code === 'number' && res.code !== 200) {
      const message = res.message || '请求失败'
      notify.error(message)
      return Promise.reject(new Error(message))
    }
    return res ? res.data : null
  },
  (error) => {
    const status = error.response?.status
    const message =
      error.response?.data?.message ||
      (error.code === 'ECONNABORTED' ? '请求超时，请稍后重试' : '网络异常，请确认后端服务已启动')
    const requestUrl = error.config?.url || ''
    const isLoginRequest = requestUrl.includes('/auth/login')

    if (status === 401 && !isLoginRequest) {
      localStorage.removeItem('mp_token')
      localStorage.removeItem('mp_user')
      const pathname = window.location.pathname
      const isLoginPage = pathname === '/login' || pathname.startsWith('/login/')
      if (!isLoginPage) {
        notify.error(message || '登录已过期，请重新登录')
        const redirect = encodeURIComponent(pathname + window.location.search)
        window.location.href = `/login?redirect=${redirect}`
        return Promise.reject(error)
      }
    }

    notify.error(message)
    return Promise.reject(error)
  }
)

export default service
