import request from '@/utils/request'

/**
 * 商品列表
 * @param {object} params { pageNum, pageSize, categoryId, keyword, sort }
 */
export function getProductList(params) {
  return request({
    url: '/product/list',
    method: 'GET',
    data: params
  })
}

/**
 * 商品详情
 * @param {number} id 商品ID
 */
export function getProductDetail(id) {
  return request({
    url: `/product/${id}`,
    method: 'GET'
  })
}

/**
 * 商品评论列表
 * @param {number} id 商品ID
 * @param {object} params { pageNum, pageSize }
 */
export function getProductComments(id, params) {
  return request({
    url: `/product/${id}/comments`,
    method: 'GET',
    data: params
  })
}

/**
 * 检查是否已收藏
 * @param {number} id 商品ID
 */
export function checkFavorite(id) {
  return request({
    url: `/product/${id}/favorite/check`,
    method: 'GET'
  })
}

/**
 * 收藏商品
 * @param {number} id 商品ID
 */
export function addFavorite(id) {
  return request({
    url: `/product/${id}/favorite`,
    method: 'POST'
  })
}

/**
 * 取消收藏
 * @param {number} id 商品ID
 */
export function removeFavorite(id) {
  return request({
    url: `/product/${id}/favorite`,
    method: 'DELETE'
  })
}

/**
 * 我的收藏列表
 * @param {object} params { pageNum, pageSize }
 */
export function getFavoriteList(params) {
  return request({
    url: '/product/favorite/list',
    method: 'GET',
    data: params
  })
}