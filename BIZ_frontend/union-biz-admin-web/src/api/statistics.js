import request from '@/utils/request'

/**
 * 获取控制台概览数据
 */
export function getOverview() {
  return request({
    url: '/statistics/overview',
    method: 'get'
  })
}

/**
 * 获取订单趋势数据
 * @param {number} days 天数
 */
export function getOrderTrend(days = 7) {
  return request({
    url: '/statistics/order-trend',
    method: 'get',
    params: { days }
  })
}

/**
 * 获取用户增长趋势数据
 * @param {number} days 天数
 */
export function getUserTrend(days = 7) {
  return request({
    url: '/statistics/user-trend',
    method: 'get',
    params: { days }
  })
}

/**
 * 获取销售额趋势数据
 * @param {number} days 天数
 */
export function getSalesTrend(days = 7) {
  return request({
    url: '/statistics/sales-trend',
    method: 'get',
    params: { days }
  })
}
