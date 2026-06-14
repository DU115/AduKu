import request from '@/utils/request'

/** 评论列表 */
export function getCommentList(params) {
  return request({ url: '/comment/list', method: 'get', params })
}

/** 删除评论 */
export function deleteComment(id) {
  return request({ url: `/comment/${id}`, method: 'delete' })
}

/** 修改评论显示状态 */
export function updateCommentShow(id, isShow) {
  return request({ url: `/comment/${id}/show`, method: 'put', params: { isShow } })
}