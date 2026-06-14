import request from '@/utils/request'

/**
 * 获取商品分类列表（树形结构）
 * @param {object} params 查询参数
 */
export function getCategoryList(params) {
  return request({
    url: '/category/list',
    method: 'get',
    params
  })
}

/**
 * 获取商品分类详情
 * @param {number} id 分类ID
 */
export function getCategoryById(id) {
  return request({
    url: `/category/${id}`,
    method: 'get'
  })
}

/**
 * 新增商品分类
 * @param {object} data 分类信息
 */
export function createCategory(data) {
  return request({
    url: '/category',
    method: 'post',
    data
  })
}

/**
 * 修改商品分类
 * @param {number} id 分类ID
 * @param {object} data 分类信息
 */
export function updateCategory(id, data) {
  return request({
    url: `/category/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除商品分类
 * @param {number} id 分类ID
 */
export function deleteCategory(id) {
  return request({
    url: `/category/${id}`,
    method: 'delete'
  })
}

/**
 * 修改分类显示状态
 * @param {number} id 分类ID
 * @param {number} isShow 显示状态
 */
export function updateCategoryShow(id, isShow) {
  return request({
    url: `/category/${id}/show`,
    method: 'put',
    params: { isShow }
  })
}
