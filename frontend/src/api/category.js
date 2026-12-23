import { CATEGORIES } from '../utils/dict'

// 后端 CategoryController 暂未实现：使用与 sql/data.sql 初始分类一致的静态字典
export const getCategories = () => Promise.resolve(CATEGORIES.map((c) => ({ ...c })))

export const getCategoryName = (id) => CATEGORIES.find((c) => c.id === Number(id))?.name || ''
