import request from '@/utils/request'

/** 品牌列表 */
export function getBrandList(params) {
  return request({ url: '/brand/list', method: 'get', params })
}

/** 品牌详情 */
export function getBrandById(id) {
  return request({ url: `/brand/${id}`, method: 'get' })
}

/** 新增品牌 */
export function createBrand(data) {
  return request({ url: '/brand', method: 'post', data })
}

/** 修改品牌 */
export function updateBrand(id, data) {
  return request({ url: `/brand/${id}`, method: 'put', data })
}

/** 删除品牌 */
export function deleteBrand(id) {
  return request({ url: `/brand/${id}`, method: 'delete' })
}