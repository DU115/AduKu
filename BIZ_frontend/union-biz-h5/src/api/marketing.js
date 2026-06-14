import request from '@/utils/request'

/* ========== 秒杀 ========== */

/**
 * 秒杀商品列表
 * @param {object} params { pageNum, pageSize }
 */
export function getSeckillList(params) {
  return request({
    url: '/seckill/list',
    method: 'GET',
    data: params
  })
}

/**
 * 秒杀商品详情
 * @param {number} seckillProductId 秒杀商品ID
 */
export function getSeckillDetail(seckillProductId) {
  return request({
    url: `/seckill/detail/${seckillProductId}`,
    method: 'GET'
  })
}

/**
 * 秒杀抢购
 * @param {object} data { seckillProductId }
 */
export function seckillBuy(data) {
  return request({
    url: '/seckill/buy',
    method: 'POST',
    data
  })
}

/* ========== 砍价 ========== */

/**
 * 砍价活动列表
 * @param {object} params { pageNum, pageSize }
 */
export function getBargainList(params) {
  return request({
    url: '/bargain/list',
    method: 'GET',
    data: params
  })
}

/**
 * 发起砍价
 * @param {object} data { activityId }
 */
export function startBargain(data) {
  return request({
    url: '/bargain/start',
    method: 'POST',
    data
  })
}

/**
 * 帮砍一刀
 * @param {object} data { recordId }
 */
export function helpBargain(data) {
  return request({
    url: '/bargain/help',
    method: 'POST',
    data
  })
}

/**
 * 砍价详情
 * @param {number} recordId 砍价记录ID
 */
export function getBargainDetail(recordId) {
  return request({
    url: `/bargain/detail/${recordId}`,
    method: 'GET'
  })
}

/**
 * 砍价成功下单
 * @param {number} recordId 砍价记录ID
 */
export function createBargainOrder(recordId) {
  return request({
    url: `/bargain/createOrder/${recordId}`,
    method: 'POST'
  })
}

/**
 * 我的砍价记录
 * @param {object} params { pageNum, pageSize, status }
 */
export function getMyBargains(params) {
  return request({
    url: '/bargain/my',
    method: 'GET',
    data: params
  })
}

/* ========== 拼团 ========== */

/**
 * 拼团商品列表
 * @param {object} params { pageNum, pageSize }
 */
export function getCombinationList(params) {
  return request({
    url: '/combination/list',
    method: 'GET',
    data: params
  })
}

/**
 * 开团
 * @param {object} data { activityId }
 */
export function startCombination(data) {
  return request({
    url: '/combination/start',
    method: 'POST',
    data
  })
}

/**
 * 参团
 * @param {object} data { recordId }
 */
export function joinCombination(data) {
  return request({
    url: '/combination/join',
    method: 'POST',
    data
  })
}

/**
 * 拼团详情
 * @param {number} recordId 拼团记录ID
 */
export function getCombinationDetail(recordId) {
  return request({
    url: `/combination/detail/${recordId}`,
    method: 'GET'
  })
}

/**
 * 进行中的拼团列表
 * @param {number} activityId 活动ID
 * @param {object} params { pageNum, pageSize }
 */
export function getActiveCombinationList(activityId, params) {
  return request({
    url: `/combination/active/${activityId}`,
    method: 'GET',
    data: params
  })
}

/* ========== 优惠券 ========== */

/**
 * 可领取优惠券列表
 * @param {object} params { pageNum, pageSize }
 */
export function getAvailableCoupons(params) {
  return request({
    url: '/coupon/list',
    method: 'GET',
    data: params
  })
}

/**
 * 领取优惠券
 * @param {number} couponId 优惠券ID
 */
export function receiveCoupon(couponId) {
  return request({
    url: `/coupon/receive/${couponId}`,
    method: 'POST'
  })
}

/**
 * 我的优惠券
 * @param {object} params { pageNum, pageSize, status }
 */
export function getMyCoupons(params) {
  return request({
    url: '/coupon/my',
    method: 'GET',
    data: params
  })
}