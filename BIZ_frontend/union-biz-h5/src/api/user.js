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