package com.itheima.found.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.found.common.exception.BusinessException;
import com.itheima.found.entity.LostItem;
import com.itheima.found.mapper.LostItemMapper;
import com.itheima.found.service.StatsService;
import com.itheima.found.util.UserContext;
import com.itheima.found.vo.StatsVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 统计业务实现：基于 lost_item 表做分组计数与比率计算。
 * <p>
 * 成功率 = 已认领 / 总数，归还率 = 已归还 / 总数，均保留两位小数；
 * 总数为 0 时比率直接取 0，避免除零。
 */
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final LostItemMapper lostItemMapper;

    /** 统计概览：仅管理员可访问 */
    @Override
    public StatsVO overview() {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限操作");
        }
        // 各维度计数：type 为 null 表示不限类型，status 为 null 表示不限状态
        long total = count(null, null);
        long lost = count(1, null);
        long found = count(2, null);
        long claimed = count(null, 1);
        long returned = count(null, 3);
        long closed = count(null, 2);

        double successRate = 0.0;
        if (total > 0) {
            successRate = BigDecimal.valueOf(claimed)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP)
                    .doubleValue();
        }
        double returnRate = 0.0;
        if (total > 0) {
            returnRate = BigDecimal.valueOf(returned)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP)
                    .doubleValue();
        }
        return new StatsVO(lost, found, claimed, returned, closed, total, successRate, returnRate);
    }

    /** 按类型 / 状态组合计数，参数为 null 时该条件不参与过滤 */
    private long count(Integer type, Integer status) {
        LambdaQueryWrapper<LostItem> wrapper = new LambdaQueryWrapper<>();
        if (type != null) {
            wrapper.eq(LostItem::getType, type);
        }
        if (status != null) {
            wrapper.eq(LostItem::getStatus, status);
        }
        Long count = lostItemMapper.selectCount(wrapper);
        return count == null ? 0L : count;
    }
}