import request from '@/utils/request'

/**
 * 用户手机号+验证码登录
 * @param {object} data { phone, code }
 */
export function loginByPhone(data) {
  return request({
    url: '/auth/login/phone',
    method: 'POST',
    data
  })
}

/**
 * 用户密码登录
 * @param {object} data { phone, password }
 */
export function loginByPassword(data) {
  return request({
    url: '/auth/login/password',
    method: 'POST',
    data
  })
}

/**
 * 用户注册
 * @param {object} data { nickname, phone, password, code }
 */
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'POST',
    data
  })
}

/**
 * 微信登录
 * @param {object} data { code }
 */
export function loginByWechat(data) {
  return request({
    url: '/auth/login/wechat',
    method: 'POST',
    data
  })
}

/**
 * 发送验证码
 * @param {string} phone 手机号
 */
export function sendVerifyCode(phone) {
  return request({
    url: '/auth/send-code',
    method: 'POST',
    data: { phone }
  })
}

/**
 * 用户退出
 */
export function logout() {
  return request({
    url: '/auth/logout',
    method: 'POST'
  })
}

/**
 * 获取当前用户信息
 */
export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'GET'
  })
}

/**
 * 修改用户信息
 * @param {object} data { nickname, avatar }
 */
export function updateUserInfo(data) {
  return request({
    url: '/user/info',
    method: 'PUT',
    data
  })
}

/**
 * 上传用户头像
 * @param {string} filePath 本地临时文件路径（H5下为blob URL，小程序/App下为本地路径）
 * @returns {Promise} 返回上传后的图片URL
 */
export function uploadAvatar(filePath) {
  const token = uni.getStorageSync('token')

  // H5 环境：使用 fetch + FormData（解决 uni.uploadFile 在 H5 下与 Vite 代理的兼容性问题）
  // #ifdef H5
  return fetch(filePath)
    .then(res => res.blob())
    .then(blob => {
      // 显式创建 File 对象并指定 MIME 类型，确保后端 validateImage 校验通过
      const file = new File([blob], 'avatar.jpg', { type: 'image/jpeg' })
      const formData = new FormData()
      formData.append('file', file)
      return fetch('/api/v1/front/user/avatar', {
        method: 'POST',
        headers: { 'Authorization': token ? `Bearer ${token}` : '' },
        body: formData
      })
    })
    .then(res => res.json())
    .then(data => {
      if (data.code === 200) {
        return data
      } else {
        uni.showToast({ title: data.msg || '上传失败', icon: 'none' })
        throw new Error(data.msg || '上传失败')
      }
    })
    .catch(err => {
      console.error('头像上传失败:', err)
      if (err.message !== '上传失败') {
        uni.showToast({ title: '上传失败: ' + (err.message || '网络错误'), icon: 'none' })
      }
      throw err
    })
  // #endif

  // #ifndef H5
  // 小程序/App 环境：使用 uni.uploadFile
  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: '/api/v1/front/user/avatar',
      filePath,
      name: 'file',
      header: {
        'Authorization': token ? `Bearer ${token}` : ''
      },
      success: (res) => {
        if (res.statusCode === 200) {
          const data = JSON.parse(res.data)
          if (data.code === 200) {
            resolve(data)
          } else {
            uni.showToast({ title: data.msg || '上传失败', icon: 'none' })
            reject(new Error(data.msg || '上传失败'))
          }
        } else {
          uni.showToast({ title: '上传失败 (' + res.statusCode + ')', icon: 'none' })
          reject(new Error('上传失败'))
        }
      },
      fail: (err) => {
        uni.showToast({ title: '网络连接失败', icon: 'none' })
        reject(err)
      }
    })
  })
  // #endif
}
