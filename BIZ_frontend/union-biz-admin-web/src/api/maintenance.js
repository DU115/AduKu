import request from '@/utils/request'

// ========== 物流公司 ==========

/** 物流公司列表 */
export function getExpressList(params) {
  return request({ url: '/maintenance/express/list', method: 'get', params })
}

/** 所有物流公司 */
export function getAllExpress() {
  return request({ url: '/maintenance/express/all', method: 'get' })
}

/** 物流公司详情 */
export function getExpressById(id) {
  return request({ url: `/maintenance/express/${id}`, method: 'get' })
}

/** 新增物流公司 */
export function createExpress(data) {
  return request({ url: '/maintenance/express', method: 'post', data })
}

/** 修改物流公司 */
export function updateExpress(id, data) {
  return request({ url: `/maintenance/express/${id}`, method: 'put', data })
}

/** 删除物流公司 */
export function deleteExpress(id) {
  return request({ url: `/maintenance/express/${id}`, method: 'delete' })
}

// ========== 配置分类 ==========

/** 配置分类列表 */
export function getConfigCategoryList(params) {
  return request({ url: '/maintenance/config-category/list', method: 'get', params })
}

/** 所有配置分类 */
export function getAllConfigCategories() {
  return request({ url: '/maintenance/config-category/all', method: 'get' })
}

/** 配置分类详情 */
export function getConfigCategoryById(id) {
  return request({ url: `/maintenance/config-category/${id}`, method: 'get' })
}

/** 新增配置分类 */
export function createConfigCategory(data) {
  return request({ url: '/maintenance/config-category', method: 'post', data })
}

/** 修改配置分类 */
export function updateConfigCategory(id, data) {
  return request({ url: `/maintenance/config-category/${id}`, method: 'put', data })
}

/** 删除配置分类 */
export function deleteConfigCategory(id) {
  return request({ url: `/maintenance/config-category/${id}`, method: 'delete' })
}

// ========== 组合数据 ==========

/** 组合数据列表 */
export function getConfigGroupList(params) {
  return request({ url: '/maintenance/config-group/list', method: 'get', params })
}

/** 根据编码获取组合数据 */
export function getConfigGroupByCode(code) {
  return request({ url: `/maintenance/config-group/code/${code}`, method: 'get' })
}

/** 组合数据详情 */
export function getConfigGroupById(id) {
  return request({ url: `/maintenance/config-group/${id}`, method: 'get' })
}

/** 新增组合数据 */
export function createConfigGroup(data) {
  return request({ url: '/maintenance/config-group', method: 'post', data })
}

/** 修改组合数据 */
export function updateConfigGroup(id, data) {
  return request({ url: `/maintenance/config-group/${id}`, method: 'put', data })
}

/** 删除组合数据 */
export function deleteConfigGroup(id) {
  return request({ url: `/maintenance/config-group/${id}`, method: 'delete' })
}

// ========== 表单配置 ==========

/** 表单配置列表 */
export function getFormConfigList(params) {
  return request({ url: '/maintenance/form-config/list', method: 'get', params })
}

/** 根据编码获取表单配置 */
export function getFormConfigByCode(code) {
  return request({ url: `/maintenance/form-config/code/${code}`, method: 'get' })
}

/** 表单配置详情 */
export function getFormConfigById(id) {
  return request({ url: `/maintenance/form-config/${id}`, method: 'get' })
}

/** 新增表单配置 */
export function createFormConfig(data) {
  return request({ url: '/maintenance/form-config', method: 'post', data })
}

/** 修改表单配置 */
export function updateFormConfig(id, data) {
  return request({ url: `/maintenance/form-config/${id}`, method: 'put', data })
}

/** 删除表单配置 */
export function deleteFormConfig(id) {
  return request({ url: `/maintenance/form-config/${id}`, method: 'delete' })
}