import request from '@/utils/request'

export function getWithdrawList(params) {
  return request({ url: '/finance/withdraw/list', method: 'get', params })
}
export function auditWithdraw(id, data) {
  return request({ url: '/finance/withdraw/' + id + '/audit', method: 'put', data })
}
export function getRechargeLogs(params) {
  return request({ url: '/finance/recharge/list', method: 'get', params })
}
export function getBalanceLogs(params) {
  return request({ url: '/finance/balance/list', method: 'get', params })
}
export function getCommissionLogs(params) {
  return request({ url: '/finance/commission/list', method: 'get', params })
}
export function getFinanceOverview() {
  return request({ url: '/finance/overview', method: 'get' })
}