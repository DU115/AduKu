import request from '@/utils/request'

/**
 * 每日签到
 */
export function signIn() {
  return request({
    url: '/integral/sign',
    method: 'POST'
  })
}

/**
 * 积分明细
 * @param {object} params { pageNum, pageSize, type }
 */
export function getIntegralLog(params) {
  return request({
    url: '/integral/log',
    method: 'GET',
    data: params
  })
}

/**
 * 签到状态
 */
export function getSignStatus() {
  return request({
    url: '/integral/signStatus',
    method: 'GET'
  })
}