import request from '@/utils/request'

/** 商品列表 */
export function getProductList(params) {
  return request({ url: '/product/list', method: 'get', params })
}

/** 商品详情 */
export function getProductById(id) {
  return request({ url: `/product/${id}`, method: 'get' })
}

/** 新增商品 */
export function createProduct(data) {
  return request({ url: '/product', method: 'post', data })
}

/** 修改商品 */
export function updateProduct(id, data) {
  return request({ url: `/product/${id}`, method: 'put', data })
}

/** 删除商品 */
export function deleteProduct(id) {
  return request({ url: `/product/${id}`, method: 'delete' })
}

/** 商品审核（上架/下架） */
export function auditProduct(id, isShow) {
  return request({ url: `/product/${id}/audit`, method: 'put', params: { isShow } })
}

/** 批量审核 */
export function batchAudit(ids, isShow) {
  return request({ url: '/product/batch/audit', method: 'put', params: { ids, isShow } })
}

/** 批量删除 */
export function batchDeleteProduct(ids) {
  return request({ url: '/product/batch', method: 'delete', data: ids })
}

/** 导出商品 */
export function exportProduct() {
  return request({ url: '/product/export', method: 'get', responseType: 'blob' })
}

/** 导入商品 */
export function importProduct(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({ url: '/product/import', method: 'post', data: formData, headers: { 'Content-Type': 'multipart/form-data' } })
}