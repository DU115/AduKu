import request from '@/utils/request'

// ========== 文章管理 ==========

/** 文章列表 */
export function getArticleList(params) {
  return request({ url: '/article/list', method: 'get', params })
}

/** 文章详情 */
export function getArticleById(id) {
  return request({ url: `/article/${id}`, method: 'get' })
}

/** 新增文章 */
export function createArticle(data) {
  return request({ url: '/article', method: 'post', data })
}

/** 修改文章 */
export function updateArticle(id, data) {
  return request({ url: `/article/${id}`, method: 'put', data })
}

/** 删除文章 */
export function deleteArticle(id) {
  return request({ url: `/article/${id}`, method: 'delete' })
}

// ========== 文章分类 ==========

/** 文章分类列表 */
export function getArticleCategoryList(params) {
  return request({ url: '/article/category/list', method: 'get', params })
}

/** 文章分类详情 */
export function getArticleCategoryById(id) {
  return request({ url: `/article/category/${id}`, method: 'get' })
}

/** 新增文章分类 */
export function createArticleCategory(data) {
  return request({ url: '/article/category', method: 'post', data })
}

/** 修改文章分类 */
export function updateArticleCategory(id, data) {
  return request({ url: `/article/category/${id}`, method: 'put', data })
}

/** 删除文章分类 */
export function deleteArticleCategory(id) {
  return request({ url: `/article/category/${id}`, method: 'delete' })
}