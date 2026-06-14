/**
 * uni.request 请求封装
 * 统一请求拦截、Token注入、错误处理
 */

const BASE_URL = '/api/v1/front'

const request = (options) => {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')

    // GET请求参数拼接
    let url = BASE_URL + options.url
    if (options.method === 'GET' && options.data) {
      const params = Object.entries(options.data)
        .filter(([, v]) => v !== undefined && v !== null && v !== '')
        .map(([k, v]) => `${encodeURIComponent(k)}=${encodeURIComponent(v)}`)
        .join('&')
      if (params) url += '?' + params
    }

    // 构建请求头，不发送空的 Authorization
    const header = {
      'Content-Type': 'application/json',
      ...options.header
    }
    if (token) {
      header['Authorization'] = `Bearer ${token}`
    }

    uni.request({
      url,
      method: options.method || 'GET',
      data: options.method === 'GET' ? {} : (options.data || {}),
      header,
      success: (res) => {
        // 调试日志：记录响应状态码
        console.log(`[Request] ${options.method || 'GET'} ${url} => statusCode: ${res.statusCode}`)

        if (res.statusCode === 200) {
          const data = res.data
          if (data.code === 200) {
            resolve(data)
          } else if (data.code === 401) {
            uni.removeStorageSync('token')
            uni.removeStorageSync('userInfo')
            uni.navigateTo({ url: '/pages/login/login' })
            reject(new Error('未登录或Token已过期'))
          } else {
            uni.showToast({ title: data.msg || '请求失败', icon: 'none' })
            reject(new Error(data.msg || '请求失败'))
          }
        } else if (res.statusCode === 401) {
          uni.removeStorageSync('token')
          uni.removeStorageSync('userInfo')
          uni.navigateTo({ url: '/pages/login/login' })
          reject(new Error('未登录'))
        } else if (res.statusCode === 403) {
          uni.showToast({ title: '权限不足', icon: 'none' })
          reject(new Error('权限不足'))
        } else if (res.statusCode === 404) {
          uni.showToast({ title: '接口不存在', icon: 'none' })
          reject(new Error('接口不存在: ' + url))
        } else if (res.statusCode === 500 || res.statusCode === 502 || res.statusCode === 503) {
          uni.showToast({ title: '服务器繁忙，请稍后再试', icon: 'none' })
          reject(new Error('服务器错误: ' + res.statusCode))
        } else {
          uni.showToast({ title: '网络请求异常 (' + res.statusCode + ')', icon: 'none' })
          reject(new Error('网络异常, statusCode=' + res.statusCode))
        }
      },
      fail: (err) => {
        console.error(`[Request] ${options.method || 'GET'} ${url} => fail:`, err)
        // 区分不同的网络失败原因
        const errMsg = (err && err.errMsg) ? err.errMsg : ''
        if (errMsg.includes('timeout')) {
          uni.showToast({ title: '请求超时，请检查网络', icon: 'none' })
        } else if (errMsg.includes('abort')) {
          uni.showToast({ title: '请求已取消', icon: 'none' })
        } else {
          uni.showToast({ title: '网络连接失败，请检查后端服务', icon: 'none' })
        }
        reject(err)
      }
    })
  })
}

export default request
