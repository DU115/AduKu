import request from '@/utils/request'

// ========== 页面模板 ==========

/** 模板列表 */
export function getPageTemplateList(params) {
  return request({ url: '/page-template/list', method: 'get', params })
}

/** 模板详情 */
export function getPageTemplateById(id) {
  return request({ url: `/page-template/${id}`, method: 'get' })
}

/** 新增模板 */
export function createPageTemplate(data) {
  return request({ url: '/page-template', method: 'post', data })
}

/** 修改模板 */
export function updatePageTemplate(id, data) {
  return request({ url: `/page-template/${id}`, method: 'put', data })
}

/** 删除模板 */
export function deletePageTemplate(id) {
  return request({ url: `/page-template/${id}`, method: 'delete' })
}

/** 发布模板 */
export function publishPageTemplate(id) {
  return request({ url: `/page-template/${id}/publish`, method: 'put' })
}

/** 取消发布 */
export function unpublishPageTemplate(id) {
  return request({ url: `/page-template/${id}/unpublish`, method: 'put' })
}

// ========== 素材管理 ==========

/** 素材列表 */
export function getMaterialList(params) {
  return request({ url: '/material/list', method: 'get', params })
}

/** 素材详情 */
export function getMaterialById(id) {
  return request({ url: `/material/${id}`, method: 'get' })
}

/** 新增素材 */
export function createMaterial(data) {
  return request({ url: '/material', method: 'post', data })
}

/** 修改素材 */
export function updateMaterial(id, data) {
  return request({ url: `/material/${id}`, method: 'put', data })
}

/** 删除素材 */
export function deleteMaterial(id) {
  return request({ url: `/material/${id}`, method: 'delete' })
}

/** 批量删除素材 */
export function batchDeleteMaterial(ids) {
  return request({ url: '/material/batch', method: 'delete', data: ids })
}

// ========== 素材分类 ==========

/** 素材分类树 */
export function getMaterialCategoryTree() {
  return request({ url: '/material-category/tree', method: 'get' })
}

/** 所有素材分类 */
export function getAllMaterialCategories() {
  return request({ url: '/material-category/all', method: 'get' })
}

/** 素材分类详情 */
export function getMaterialCategoryById(id) {
  return request({ url: `/material-category/${id}`, method: 'get' })
}

/** 新增素材分类 */
export function createMaterialCategory(data) {
  return request({ url: '/material-category', method: 'post', data })
}

/** 修改素材分类 */
export function updateMaterialCategory(id, data) {
  return request({ url: `/material-category/${id}`, method: 'put', data })
}

/** 删除素材分类 */
export function deleteMaterialCategory(id) {
  return request({ url: `/material-category/${id}`, method: 'delete' })
}

// ========== 主题配置 ==========

/** 获取当前主题 */
export function getCurrentTheme() {
  return request({ url: '/theme/current', method: 'get' })
}

/** 更新主题 */
export function updateTheme(data) {
  return request({ url: '/theme', method: 'put', data })
}

/** 获取预设主题列表 */
export function getPresetThemes() {
  return request({ url: '/theme/presets', method: 'get' })
}

/** 应用预设主题 */
export function applyPresetTheme(id) {
  return request({ url: `/theme/apply/${id}`, method: 'put' })
}

// ========== 氛围图 ==========

/** 氛围图列表 */
export function getAtmosphereList(params) {
  return request({ url: '/decoration/atmosphere/list', method: 'get', params })
}

/** 氛围图详情 */
export function getAtmosphereById(id) {
  return request({ url: `/decoration/atmosphere/${id}`, method: 'get' })
}

/** 按类型查询氛围图 */
export function getAtmosphereByType(type) {
  return request({ url: `/decoration/atmosphere/type/${type}`, method: 'get' })
}

/** 新增氛围图 */
export function createAtmosphere(data) {
  return request({ url: '/decoration/atmosphere', method: 'post', data })
}

/** 修改氛围图 */
export function updateAtmosphere(id, data) {
  return request({ url: `/decoration/atmosphere/${id}`, method: 'put', data })
}

/** 删除氛围图 */
export function deleteAtmosphere(id) {
  return request({ url: `/decoration/atmosphere/${id}`, method: 'delete' })
}

/** 更新氛围图状态 */
export function updateAtmosphereStatus(id, status) {
  return request({ url: `/decoration/atmosphere/${id}/status`, method: 'put', params: { status } })
}

// ========== 活动边框 ==========

/** 边框列表 */
export function getFrameList(params) {
  return request({ url: '/decoration/frame/list', method: 'get', params })
}

/** 边框详情 */
export function getFrameById(id) {
  return request({ url: `/decoration/frame/${id}`, method: 'get' })
}

/** 按类型查询边框 */
export function getFrameByType(type) {
  return request({ url: `/decoration/frame/type/${type}`, method: 'get' })
}

/** 新增边框 */
export function createFrame(data) {
  return request({ url: '/decoration/frame', method: 'post', data })
}

/** 修改边框 */
export function updateFrame(id, data) {
  return request({ url: `/decoration/frame/${id}`, method: 'put', data })
}

/** 删除边框 */
export function deleteFrame(id) {
  return request({ url: `/decoration/frame/${id}`, method: 'delete' })
}

/** 更新边框状态 */
export function updateFrameStatus(id, status) {
  return request({ url: `/decoration/frame/${id}/status`, method: 'put', params: { status } })
}