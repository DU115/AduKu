import request from '@/utils/request'

/**
 * 购物车列表
 */
export function getCartList() {
  return request({
    url: '/cart/list',
    method: 'GET'
  })
}

/**
 * 添加购物车
 * @param {object} data { productId, skuId, num }
 */
export function addToCart(data) {
  return request({
    url: '/cart/add',
    method: 'POST',
    data
  })
}

/**
 * 修改购物车商品数量
 * @param {object} data { cartId, num }
 */
export function updateCartNum(data) {
  return request({
    url: '/cart/num',
    method: 'PUT',
    data
  })
}

/**
 * 删除购物车项
 * @param {number} id 购物车项ID
 */
export function deleteCartItem(id) {
  return request({
    url: `/cart/${id}`,
    method: 'DELETE'
  })
}

/**
 * 勾选/取消勾选购物车项
 * @param {object} data { cartIds: [], checked: 0|1 }
 */
export function checkCart(data) {
  return request({
    url: '/cart/check',
    method: 'PUT',
    data
  })
}

/**
 * 购物车总数
 */
export function getCartCount() {
  return request({
    url: '/cart/count',
    method: 'GET'
  })
}

/**
 * 清空购物车
 */
export function clearCart() {
  return request({
    url: '/cart/clear',
    method: 'DELETE'
  })
}
