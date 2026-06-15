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

/**
 * 提交评论
 * @param {object} data { productId, orderId, star, content, pictures }
 */
export function submitComment(data) {
  return request({
    url: '/product/comment',
    method: 'POST',
    data
  })
}

/**
 * 上传评论图片
 * @param {string} filePath 本地文件路径
 */
export function uploadCommentImage(filePath) {
  return new Promise((resolve, reject) => {
    const token = uni.getStorageSync('token')
    const baseUrl = '/api/v1/front'
    uni.uploadFile({
      url: baseUrl + '/product/comment/image',
      filePath: filePath,
      name: 'file',
      header: {
        'Authorization': token ? 'Bearer ' + token : ''
      },
      success: (res) => {
        try {
          const data = JSON.parse(res.data)
          if (data.code === 200) {
            resolve(data)
          } else {
            reject(new Error(data.msg || '上传失败'))
          }
        } catch (e) {
          reject(new Error('上传失败'))
        }
      },
      fail: (err) => {
        reject(err)
      }
    })
  })
}
