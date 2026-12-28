import Vue from 'vue'
import axios from 'axios'
import { Message } from 'element-ui'
import router from '../router'

const http = axios.create({
  baseURL: '/api',
  timeout: 5000
})

http.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('token')
  if (token) {
    config.headers.authorization = token
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    if (!response.data.success) {
      return Promise.reject(response.data.errorMsg)
    }
    return response.data
  },
  (error) => {
    if (error.response && error.response.status === 401) {
      setTimeout(() => {
        router.push('/login')
      }, 200)
      return Promise.reject('请先登录')
    }
    return Promise.reject('服务器异常')
  }
)

Vue.prototype.$http = http
Vue.prototype.$message = Message

export default http
