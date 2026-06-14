import request from '@/utils/request'

/**
 * 获取商品分类列表（树形结构）
 */
export function getCategoryList() {
  return request({
    url: '/product/category/tree',
    method: 'GET'
  })
}