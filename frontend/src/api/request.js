import axios from 'axios'
import { ElMessage } from 'element-plus'

export const TOKEN_KEY = 'cl_token'

const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

let redirecting = false

function handleUnauthorized(message, config) {
  // 登录接口返回 401 表示账号密码错误，不按“登录失效”处理
  if ((config?.url || '').includes('/auth/login')) {
    ElMessage.error(message || '用户名或密码错误')
    return
  }
  localStorage.removeItem(TOKEN_KEY)
  if (redirecting) return
  redirecting = true
  ElMessage.warning(message || '登录已失效，请重新登录')
  setTimeout(() => {
    redirecting = false
  }, 1500)
  if (!window.location.pathname.startsWith('/login')) {
    const redirect = encodeURIComponent(window.location.pathname + window.location.search)
    window.location.href = `/login?redirect=${redirect}`
  }
}

service.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers = config.headers || {}
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 后端统一返回结构：{ code, message, data }
service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res && typeof res === 'object' && 'code' in res) {
      if (res.code === 200) return res.data
      if (res.code === 401) {
        handleUnauthorized(res.message, response.config)
        return Promise.reject(new Error(res.message || '未登录'))
      }
      if (res.code === 403) {
        ElMessage.error(res.message || '无权限执行该操作')
        return Promise.reject(new Error(res.message || '无权限执行该操作'))
      }
      ElMessage.error(res.message || '请求失败')
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message
    if (status === 401) {
      handleUnauthorized(message, error.config)
      return Promise.reject(error)
    }
    const msg = message || (error.code === 'ECONNABORTED' ? '请求超时，请稍后重试' : '网络异常，请检查后端服务是否已启动')
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default service
