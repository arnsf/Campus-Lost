import request from './request'

// 管理员：统计概览
// 字段：lostCount、foundCount、claimedCount、returnedCount、closedCount、totalCount、successRate、returnRate
export const getStatsOverview = () => request.get('/stats/overview')
