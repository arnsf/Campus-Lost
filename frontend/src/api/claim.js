import request from './request'

// 提交认领申请：POST /api/items/{itemId}/claims，body { reason }
export const submitClaim = (itemId, data) => request.post(`/items/${itemId}/claims`, data)

// 我的认领申请（登录用户）
export const getMyClaims = () => request.get('/claims/my')

// 某物品的认领申请列表（发布者 / 管理员）
export const getItemClaims = (itemId) => request.get(`/items/${itemId}/claims`)

// 审核认领申请：body { status: 1 通过 / 2 拒绝, rejectReason }
export const auditClaim = (id, data) => request.put(`/claims/${id}/audit`, data)
