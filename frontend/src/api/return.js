import request from './request'

// 确认归还/找回：PUT /api/items/{id}/return（发布者本人或管理员）
// body: { claimId?, returnTime?, method?, remark? }
// claimId 传已通过的认领申请 ID（归还人为认领人）；不传视为发布者自行找回/归还
export const confirmReturn = (itemId, data) => request.put(`/items/${itemId}/return`, data)

// 查询某物品归还记录（公开接口，未归还时返回 null）
export const getItemReturn = (itemId) => request.get(`/items/${itemId}/return`)

// 管理员：归还记录分页流水（keyword 模糊匹配物品标题）
export const getAdminReturns = (params) => request.get('/admin/returns', { params })
