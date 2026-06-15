import request from '@/utils/request'

/** 订单列表 */
export function getOrderList(params) {
  return request({ url: '/order/list', method: 'get', params })
}

/** 订单详情 */
export function getOrderById(id) {
  return request({ url: `/order/${id}`, method: 'get' })
}

/** 订单发货 */
export function deliverOrder(id, data) {
  return request({ url: `/order/${id}/deliver`, method: 'put', data })
}

/** 退款审核 */
export function auditRefund(id, data) {
  return request({ url: `/order/${id}/refund/audit`, method: 'post', params: data })
}

/** 订单状态统计 */
export function getStatusStats() {
  return request({ url: '/order/status-stats', method: 'get' })
}

/** 导出订单 */
export function exportOrder(params) {
  return request({ url: '/order/export', method: 'get', params, responseType: 'blob' })
}