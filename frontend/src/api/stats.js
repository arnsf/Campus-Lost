import request from './request'

// 管理员：统计概览（失物数、招领数、已认领数、总信息数、认领成功率）
export const getStatsOverview = () => request.get('/stats/overview')
