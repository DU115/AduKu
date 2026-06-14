import request from '@/utils/request'

/** 用户列表 */
export function getUserList(params) {
  return request({ url: '/user/list', method: 'get', params })
}

/** 用户详情 */
export function getUserById(id) {
  return request({ url: `/user/${id}`, method: 'get' })
}

/** 修改用户 */
export function updateUser(id, data) {
  return request({ url: `/user/${id}`, method: 'put', data })
}

/** 修改用户状态 */
export function updateUserStatus(id, status) {
  return request({ url: `/user/${id}/status`, method: 'put', params: { status } })
}

/** 批量设置分组 */
export function batchSetGroup(userIds, groupId) {
  return request({ url: '/user/batch/group', method: 'put', params: { userIds, groupId } })
}

/** 批量设置标签 */
export function batchSetTags(userIds, tagIds) {
  return request({ url: '/user/batch/tags', method: 'put', params: { userIds, tagIds } })
}

/** 批量设置等级 */
export function batchSetLevel(userIds, levelId) {
  return request({ url: '/user/batch/level', method: 'put', params: { userIds, levelId } })
}

// ========== 用户分组 ==========

/** 分组列表 */
export function getGroupList(params) {
  return request({ url: '/user/group/list', method: 'get', params })
}

/** 分组详情 */
export function getGroupById(id) {
  return request({ url: `/user/group/${id}`, method: 'get' })
}

/** 新增分组 */
export function createGroup(data) {
  return request({ url: '/user/group', method: 'post', data })
}

/** 修改分组 */
export function updateGroup(id, data) {
  return request({ url: `/user/group/${id}`, method: 'put', data })
}

/** 删除分组 */
export function deleteGroup(id) {
  return request({ url: `/user/group/${id}`, method: 'delete' })
}

// ========== 用户标签 ==========

/** 标签列表 */
export function getTagList(params) {
  return request({ url: '/user/tag/list', method: 'get', params })
}

/** 标签详情 */
export function getTagById(id) {
  return request({ url: `/user/tag/${id}`, method: 'get' })
}

/** 新增标签 */
export function createTag(data) {
  return request({ url: '/user/tag', method: 'post', data })
}

/** 修改标签 */
export function updateTag(id, data) {
  return request({ url: `/user/tag/${id}`, method: 'put', data })
}

/** 删除标签 */
export function deleteTag(id) {
  return request({ url: `/user/tag/${id}`, method: 'delete' })
}

// ========== 用户等级 ==========

/** 等级列表 */
export function getLevelList(params) {
  return request({ url: '/user/level/list', method: 'get', params })
}

/** 等级详情 */
export function getLevelById(id) {
  return request({ url: `/user/level/${id}`, method: 'get' })
}

/** 新增等级 */
export function createLevel(data) {
  return request({ url: '/user/level', method: 'post', data })
}

/** 修改等级 */
export function updateLevel(id, data) {
  return request({ url: `/user/level/${id}`, method: 'put', data })
}

/** 删除等级 */
export function deleteLevel(id) {
  return request({ url: `/user/level/${id}`, method: 'delete' })
}