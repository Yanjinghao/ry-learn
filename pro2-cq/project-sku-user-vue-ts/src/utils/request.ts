import axios from 'axios'
import { useUserStore } from '@/stores/user'

const request = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

request.interceptors.request.use((config) => {
  const user = useUserStore()
  if (user.token) {
    config.headers.authentication = user.token
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const res = response.data
    // 后端约定成功码为 1
    if (res && typeof res.code !== 'undefined' && res.code !== 1) {
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res
  },
  (error) => {
    const status = error.response?.status
    if (status === 401) {
      const user = useUserStore()
      user.logout()
      if (!location.hash.includes('/login')) {
        location.hash = '#/login'
      }
      return Promise.reject(new Error('未登录或登录已失效'))
    }
    if (status === 404) {
      return Promise.reject(new Error('接口尚未实现（404），请先完成后端对应天数'))
    }
    return Promise.reject(new Error(error.response?.data?.msg || error.message || '网络错误'))
  },
)

export default request
