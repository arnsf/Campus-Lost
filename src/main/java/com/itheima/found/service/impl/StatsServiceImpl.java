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

@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final LostItemMapper lostItemMapper;

    @Override
    public StatsVO overview() {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限操作");
        }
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
