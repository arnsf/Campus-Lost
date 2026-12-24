import request from './request'

// 发表留言 / 回复（需登录）：parentId 为空为留言，非空为回复
export const addComment = (itemId, data) => request.post(`/items/${itemId}/comments`, data)

// 删除留言（本人或管理员；连带删除其直接回复）
export const deleteComment = (id) => request.delete(`/comments/${id}`)
