import request from '@/utils/request'

export function getCouponList(params) {
  return request({ url: '/coupon/list', method: 'get', params })
}
export function getCouponById(id) {
  return request({ url: '/coupon/' + id, method: 'get' })
}
export function createCoupon(data) {
  return request({ url: '/coupon', method: 'post', data })
}
export function updateCoupon(id, data) {
  return request({ url: '/coupon/' + id, method: 'put', data })
}
export function deleteCoupon(id) {
  return request({ url: '/coupon/' + id, method: 'delete' })
}