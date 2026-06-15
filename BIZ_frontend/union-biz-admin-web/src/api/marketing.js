import request from '@/utils/request'

// ========== 秒杀管理 ==========

/** 秒杀活动列表 */
export function getSeckillList(params) {
  return request({ url: '/marketing/seckill/list', method: 'get', params })
}

/** 秒杀活动详情 */
export function getSeckillById(id) {
  return request({ url: `/marketing/seckill/${id}`, method: 'get' })
}

/** 新增秒杀活动 */
export function createSeckill(data) {
  return request({ url: '/marketing/seckill', method: 'post', data })
}

/** 修改秒杀活动 */
export function updateSeckill(id, data) {
  return request({ url: `/marketing/seckill/${id}`, method: 'put', data })
}

/** 删除秒杀活动 */
export function deleteSeckill(id) {
  return request({ url: `/marketing/seckill/${id}`, method: 'delete' })
}

// ========== 秒杀商品 ==========

/** 查询活动下的秒杀商品列表 */
export function getSeckillProducts(activityId) {
  return request({ url: `/marketing/seckill/${activityId}/products`, method: 'get' })
}

/** 新增秒杀商品 */
export function createSeckillProduct(data) {
  return request({ url: '/marketing/seckill/product', method: 'post', data })
}

/** 修改秒杀商品 */
export function updateSeckillProduct(id, data) {
  return request({ url: `/marketing/seckill/product/${id}`, method: 'put', data })
}

/** 删除秒杀商品 */
export function deleteSeckillProduct(id) {
  return request({ url: `/marketing/seckill/product/${id}`, method: 'delete' })
}

// ========== 砍价管理 ==========

/** 砍价活动列表 */
export function getBargainList(params) {
  return request({ url: '/marketing/bargain/list', method: 'get', params })
}

/** 砍价活动详情 */
export function getBargainById(id) {
  return request({ url: `/marketing/bargain/${id}`, method: 'get' })
}

/** 新增砍价活动 */
export function createBargain(data) {
  return request({ url: '/marketing/bargain', method: 'post', data })
}

/** 修改砍价活动 */
export function updateBargain(id, data) {
  return request({ url: `/marketing/bargain/${id}`, method: 'put', data })
}

/** 删除砍价活动 */
export function deleteBargain(id) {
  return request({ url: `/marketing/bargain/${id}`, method: 'delete' })
}

// ========== 拼团管理 ==========

/** 拼团活动列表 */
export function getCombinationList(params) {
  return request({ url: '/marketing/combination/list', method: 'get', params })
}

/** 拼团活动详情 */
export function getCombinationById(id) {
  return request({ url: `/marketing/combination/${id}`, method: 'get' })
}

/** 新增拼团活动 */
export function createCombination(data) {
  return request({ url: '/marketing/combination', method: 'post', data })
}

/** 修改拼团活动 */
export function updateCombination(id, data) {
  return request({ url: `/marketing/combination/${id}`, method: 'put', data })
}

/** 删除拼团活动 */
export function deleteCombination(id) {
  return request({ url: `/marketing/combination/${id}`, method: 'delete' })
}