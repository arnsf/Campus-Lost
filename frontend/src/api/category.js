import request from './request'

// 公开：启用中的分类列表（发布/搜索下拉使用）
export const getCategories = () => request.get('/categories')

// 管理员：全部分类（含停用分类，管理页使用）
export const getAllCategories = () => request.get('/categories/all')

// 管理员：新增分类（name 必填；sort 默认 0，status 默认 1）
export const createCategory = (data) => request.post('/categories', data)

// 管理员：修改分类（name 必填；sort / status 传 null 时保持原值）
export const updateCategory = (id, data) => request.put(`/categories/${id}`, data)

// 管理员：删除分类（分类下存在物品信息时不可删除）
export const deleteCategory = (id) => request.delete(`/categories/${id}`)
