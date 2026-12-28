import request from './request'

// 分页组合搜索：type / keyword / categoryId / status / page / size
export const getItems = (params) => request.get('/items', { params })

// 详情：含图片 images、留言 comments
export const getItem = (id) => request.get(`/items/${id}`)

// 发布信息（需登录）
export const createItem = (data) => request.post('/items', data)

// 修改自己发布的信息（发布者 / 管理员）
export const updateItem = (id, data) => request.put(`/items/${id}`, data)

// 逻辑删除（发布者 / 管理员）
export const deleteItem = (id) => request.delete(`/items/${id}`)

// 关闭信息（发布者 / 管理员，仅待认领状态可关闭，关闭后自动拒绝待审核认领）
export const closeItem = (id) => request.put(`/items/${id}/close`)

// 管理员：物品分页（含已删除），deleted：0 未删 / 1 已删（不传为全部）
export const getAdminItems = (params) => request.get('/admin/items', { params })

// 后端暂未提供“我的发布”接口：分页拉取全部信息，返回完整列表，由前端按 userId 过滤
export async function getAllItems() {
  const size = 100
  let page = 1
  let total = 0
  const all = []
  do {
    const data = await getItems({ page, size })
    const records = data.records || []
    total = data.total || 0
    all.push(...records)
    page += 1
  } while (all.length < total && page <= 50)
  return all
}
