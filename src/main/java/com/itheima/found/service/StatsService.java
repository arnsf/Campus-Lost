package com.itheima.found.service;

import com.itheima.found.vo.StatsVO;

/**
 * 统计业务：为管理端提供数据概览。
 */
public interface StatsService {

    /** 统计概览：失物数、招领数、已认领数、已归还数、已关闭数、总数与各比率（仅管理员） */
    StatsVO overview();
}