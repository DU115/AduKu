import request from '@/utils/request'

// Role
export function getRoleList(params) { return request({ url: '/sys/role/list', method: 'get', params }) }
export function getRoleById(id) { return request({ url: '/sys/role/' + id, method: 'get' }) }
export function createRole(data) { return request({ url: '/sys/role', method: 'post', data }) }
export function updateRole(id, data) { return request({ url: '/sys/role/' + id, method: 'put', data }) }
export function deleteRole(id) { return request({ url: '/sys/role/' + id, method: 'delete' }) }
export function updateRoleStatus(id, status) { return request({ url: '/sys/role/' + id + '/status', method: 'put', params: { status } }) }
export function assignMenus(id, menuIds) { return request({ url: '/sys/role/' + id + '/menus', method: 'put', data: menuIds }) }

// Admin
export function getAdminList(params) { return request({ url: '/sys/admin/list', method: 'get', params }) }
export function getAdminById(id) { return request({ url: '/sys/admin/' + id, method: 'get' }) }
export function createAdmin(data) { return request({ url: '/sys/admin', method: 'post', data }) }
export function updateAdmin(id, data) { return request({ url: '/sys/admin/' + id, method: 'put', data }) }
export function deleteAdmin(id) { return request({ url: '/sys/admin/' + id, method: 'delete' }) }
export function updateAdminStatus(id, status) { return request({ url: '/sys/admin/' + id + '/status', method: 'put', params: { status } }) }
export function resetPassword(id, password) { return request({ url: '/sys/admin/' + id + '/reset-password', method: 'put', params: { password } }) }

// Menu
export function getMenuList(params) { return request({ url: '/sys/menu/list', method: 'get', params }) }
export function getMenuById(id) { return request({ url: '/sys/menu/' + id, method: 'get' }) }
export function createMenu(data) { return request({ url: '/sys/menu', method: 'post', data }) }
export function updateMenu(id, data) { return request({ url: '/sys/menu/' + id, method: 'put', data }) }
export function deleteMenu(id) { return request({ url: '/sys/menu/' + id, method: 'delete' }) }

// System Config
export function getConfigList() { return request({ url: '/system/config/list', method: 'get' }) }
export function getConfigValue(key) { return request({ url: '/system/config/' + key, method: 'get' }) }
export function saveConfig(data) { return request({ url: '/system/config', method: 'post', data }) }
export function batchUpdateConfig(data) { return request({ url: '/system/config/batch', method: 'post', data }) }

// Notification
export function getNotificationConfigList() { return request({ url: '/notification/config/list', method: 'get' }) }
export function updateNotificationConfig(data) { return request({ url: '/notification/config', method: 'put', data }) }

// Freight
export function getFreightTemplateList(params) { return request({ url: '/freight-template/list', method: 'get', params }) }
export function getFreightTemplateById(id) { return request({ url: '/freight-template/' + id, method: 'get' }) }
export function createFreightTemplate(data) { return request({ url: '/freight-template', method: 'post', data }) }
export function updateFreightTemplate(id, data) { return request({ url: '/freight-template/' + id, method: 'put', data }) }
export function deleteFreightTemplate(id) { return request({ url: '/freight-template/' + id, method: 'delete' }) }

// Pickup Point
export function getPickupPointList(params) { return request({ url: '/pickup-point/list', method: 'get', params }) }
export function getPickupPointById(id) { return request({ url: '/pickup-point/' + id, method: 'get' }) }
export function createPickupPoint(data) { return request({ url: '/pickup-point', method: 'post', data }) }
export function updatePickupPoint(id, data) { return request({ url: '/pickup-point/' + id, method: 'put', data }) }
export function deletePickupPoint(id) { return request({ url: '/pickup-point/' + id, method: 'delete' }) }

// Verifier
export function getVerifierList(params) { return request({ url: '/verifier/list', method: 'get', params }) }
export function getVerifierById(id) { return request({ url: '/verifier/' + id, method: 'get' }) }
export function createVerifier(data) { return request({ url: '/verifier', method: 'post', data }) }
export function updateVerifier(id, data) { return request({ url: '/verifier/' + id, method: 'put', data }) }
export function deleteVerifier(id) { return request({ url: '/verifier/' + id, method: 'delete' }) }