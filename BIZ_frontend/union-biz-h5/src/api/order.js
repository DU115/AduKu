import request from '@/utils/request'

/**
 * 创建订单
 * @param {object} data { addressId, couponId, couponDiscount, useIntegral, remark }
 */
export function createOrder(data) {
  return request({
    url: '/order/create',
    method: 'POST',
    data
  })
}

/**
 * 订单支付（模拟）
 * @param {object} data { orderId, payType }
 */
export function payOrder(data) {
  return request({
    url: '/order/pay',
    method: 'POST',
    data
  })
}

/**
 * 订单列表
 * @param {object} params { pageNum, pageSize, status }
 */
export function getOrderList(params) {
  return request({
    url: '/order/list',
    method: 'GET',
    data: params
  })
}

/**
 * 订单详情
 * @param {number} id 订单ID
 */
export function getOrderDetail(id) {
  return request({
    url: `/order/${id}`,
    method: 'GET'
  })
}

/**
 * 取消订单
 * @param {number} id 订单ID
 */
export function cancelOrder(id) {
  return request({
    url: `/order/${id}/cancel`,
    method: 'POST'
  })
}

/**
 * 确认收货
 * @param {number} id 订单ID
 */
export function confirmOrder(id) {
  return request({
    url: `/order/${id}/confirm`,
    method: 'POST'
  })
}

/**
 * 申请退款
 * @param {number} id 订单ID
 * @param {object} data { reason }
 */
export function applyRefund(id, data) {
  return request({
    url: `/order/${id}/refund`,
    method: 'POST',
    data
  })
}