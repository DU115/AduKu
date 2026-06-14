import request from '@/utils/request'

/**
 * 余额充值
 * @param {object} data { amount }
 */
export function recharge(data) {
  return request({
    url: '/finance/recharge',
    method: 'POST',
    data
  })
}

/**
 * 余额变动记录
 * @param {object} params { pageNum, pageSize, type }
 */
export function getBalanceLog(params) {
  return request({
    url: '/finance/balance/log',
    method: 'GET',
    data: params
  })
}

/**
 * 佣金记录
 * @param {object} params { pageNum, pageSize }
 */
export function getCommissionLog(params) {
  return request({
    url: '/finance/commission/log',
    method: 'GET',
    data: params
  })
}

/**
 * 佣金概览
 */
export function getCommissionInfo() {
  return request({
    url: '/finance/commission/info',
    method: 'GET'
  })
}

/**
 * 申请提现
 * @param {object} data { amount, payType, accountInfo }
 */
export function applyWithdraw(data) {
  return request({
    url: '/finance/withdraw/apply',
    method: 'POST',
    data
  })
}

/**
 * 我的提现记录
 * @param {object} params { pageNum, pageSize }
 */
export function getWithdrawList(params) {
  return request({
    url: '/finance/withdraw/list',
    method: 'GET',
    data: params
  })
}