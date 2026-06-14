import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
  baseURL: '/api/v1/admin',
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json'
  }
})

/**
 * 检查JWT Token是否已过期（基于客户端时间）
 * @param {string} token JWT Token
 * @returns {boolean} true=已过期, false=未过期
 */
function isTokenExpired(token) {
  try {
    const payload = JSON.parse(atob(token.split('.')[1]))
    // exp 是秒级时间戳
    if (payload.exp) {
      return Date.now() >= payload.exp * 1000
    }
    return false
  } catch {
    // 无法解析的 token 视为已过期
    return true
  }
}

/**
 * 清除登录状态并跳转到登录页
 */
function handleUnauthorized() {
  localStorage.removeItem('token')
  ElMessage.warning('登录已过期，请重新登录')
  // 使用 setTimeout 避免在路由守卫期间跳转导致的导航重复
  setTimeout(() => {
    router.push('/login')
  }, 100)
}

// 请求拦截器 - 注入 Token
service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      // 客户端检查 Token 是否已过期
      if (isTokenExpired(token)) {
        handleUnauthorized()
        // 抛出错误阻止请求发出
        return Promise.reject(new Error('Token已过期'))
      }
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 统一处理错误
service.interceptors.response.use(
  response => {
    // 处理二进制流响应（如文件下载）
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res.code !== 200) {
      ElMessage.error(res.msg || '请求失败')
      if (res.code === 401) {
        handleUnauthorized()
      }
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res
  },
  error => {
    if (error.response) {
      switch (error.response.status) {
        case 401:
          handleUnauthorized()
          break
        case 403:
          ElMessage.error('无权限访问')
          break
        case 404:
          ElMessage.error('请求资源不存在')
          break
        case 500:
          ElMessage.error('服务器内部错误')
          break
        default:
          ElMessage.error(error.message || '网络异常')
      }
    } else {
      ElMessage.error('网络连接失败')
    }
    return Promise.reject(error)
  }
)

export default service
