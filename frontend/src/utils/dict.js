// 业务字典：与 sql/schema.sql 中的字段取值一一对应，全站统一使用
export const ITEM_TYPE = {
  1: { label: '寻物启事', color: 'warning', desc: '我丢了东西，希望有人帮忙寻找' },
  2: { label: '失物招领', color: 'success', desc: '我捡到了东西，寻找失主' }
}

export const ITEM_STATUS = {
  0: { label: '待认领', color: 'warning' },
  1: { label: '已认领', color: 'success' },
  2: { label: '已关闭', color: 'info' },
  3: { label: '已归还', color: 'primary' }
}

export const CLAIM_STATUS = {
  0: { label: '待审核', color: 'warning' },
  1: { label: '已通过', color: 'success' },
  2: { label: '已拒绝', color: 'danger' }
}

export const USER_ROLE = {
  user: { label: '普通用户', color: 'info' },
  admin: { label: '管理员', color: 'danger' }
}

// 分类名称兜底字典：正常数据优先使用后端返回的 categoryName，仅在缺失时按 id 回退
export const CATEGORIES = [
  { id: 1, name: '证件' },
  { id: 2, name: '钥匙' },
  { id: 3, name: '电子设备' },
  { id: 4, name: '书籍' },
  { id: 5, name: '衣物' },
  { id: 6, name: '其他' }
]

export const typeLabel = (v) => ITEM_TYPE[v]?.label || '未知'
export const typeColor = (v) => ITEM_TYPE[v]?.color || 'info'
export const statusLabel = (v) => ITEM_STATUS[v]?.label || '未知'
export const statusColor = (v) => ITEM_STATUS[v]?.color || 'info'
export const claimStatusLabel = (v) => CLAIM_STATUS[v]?.label || '未知'
export const claimStatusColor = (v) => CLAIM_STATUS[v]?.color || 'info'
export const categoryName = (id) => CATEGORIES.find((c) => c.id === Number(id))?.name || '未分类'
