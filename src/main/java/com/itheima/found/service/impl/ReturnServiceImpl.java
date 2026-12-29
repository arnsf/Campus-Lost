package com.itheima.found.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.found.common.ErrorCode;
import com.itheima.found.common.PageVO;
import com.itheima.found.common.exception.BusinessException;
import com.itheima.found.dto.ReturnDTO;
import com.itheima.found.entity.Claim;
import com.itheima.found.entity.ItemReturn;
import com.itheima.found.entity.LostItem;
import com.itheima.found.mapper.ClaimMapper;
import com.itheima.found.mapper.ItemReturnMapper;
import com.itheima.found.mapper.LostItemMapper;
import com.itheima.found.service.PrincipalService;
import com.itheima.found.service.ReturnService;
import com.itheima.found.util.UserContext;
import com.itheima.found.vo.ItemReturnVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 归还业务实现：确认归还并生成归还记录。
 * <p>
 * 支持两种来源：基于已通过的认领申请归还，或发布者自行找回；
 * 物品状态最终统一转为「已归还」，并冗余记录当时的物品与发布者信息。
 */
@Service
@RequiredArgsConstructor
public class ReturnServiceImpl implements ReturnService {

    /** 物品状态：待认领 */
    private static final int STATUS_PENDING = 0;
    /** 物品状态：已认领 */
    private static final int STATUS_CLAIMED = 1;
    /** 物品状态：已关闭 */
    private static final int STATUS_CLOSED = 2;
    /** 物品状态：已归还 */
    private static final int STATUS_RETURNED = 3;

    private final ItemReturnMapper itemReturnMapper;
    private final LostItemMapper lostItemMapper;
    private final ClaimMapper claimMapper;
    private final PrincipalService principalService;

    /** 确认归还：仅发布者或管理员可操作，写入归还记录并把物品置为已归还 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ItemReturnVO confirmReturn(Long itemId, ReturnDTO dto) {
        Long confirmerId = requireLogin();
        LostItem item = lostItemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException(404, "信息不存在");
        }
        if (!confirmerId.equals(item.getUserId()) && !UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限确认该物品的归还");
        }
        Integer status = item.getStatus();
        if (status == null) {
            throw new BusinessException(ErrorCode.ITEM_STATUS_NOT_ALLOWED, "物品状态异常");
        }
        if (status == STATUS_RETURNED) {
            throw new BusinessException(ErrorCode.ITEM_RETURNED, "该物品已确认归还，请勿重复操作");
        }
        if (status == STATUS_CLOSED) {
            throw new BusinessException(ErrorCode.ITEM_STATUS_NOT_ALLOWED, "该物品已关闭，不可确认归还");
        }
        // 仅 待认领(0) / 已认领(1) 可确认归还

        // 归还人解析：传 claimId 则取已通过的认领申请；否则视为发布者自行找回，归还人为空
        Long claimId = dto.getClaimId();
        Long returnerUserId = null;
        if (claimId != null) {
            Claim claim = claimMapper.selectById(claimId);
            if (claim == null || !itemId.equals(claim.getItemId())) {
                throw new BusinessException(400, "认领申请不属于该物品");
            }
            if (claim.getStatus() == null || claim.getStatus() != 1) {
                throw new BusinessException(400, "仅可基于已通过的认领申请确认归还");
            }
            returnerUserId = claim.getClaimUserId();
        }

        // 一件物品最多一条归还记录（uk_item_id 兜底）
        ItemReturn existing = itemReturnMapper.selectOne(new LambdaQueryWrapper<ItemReturn>()
                .eq(ItemReturn::getItemId, itemId));
        if (existing != null) {
            throw new BusinessException(ErrorCode.ITEM_RETURNED, "该物品已存在归还记录");
        }

        LocalDateTime now = LocalDateTime.now();
        ItemReturn rec = new ItemReturn();
        rec.setItemId(itemId);
        rec.setItemTitle(item.getTitle());
        rec.setPublisherUserId(item.getUserId());
        rec.setClaimId(claimId);
        rec.setReturnerUserId(returnerUserId);
        rec.setConfirmerUserId(confirmerId);
        rec.setReturnTime(dto.getReturnTime());
        rec.setConfirmTime(now);
        rec.setMethod(StringUtils.hasText(dto.getMethod()) ? dto.getMethod().trim() : null);
        rec.setRemark(StringUtils.hasText(dto.getRemark()) ? dto.getRemark().trim()
                : (returnerUserId == null ? "发布者确认自行找回/归还" : null));
        rec.setCreatedAt(now);
        itemReturnMapper.insert(rec);

        // 物品状态流转到「已归还」
        item.setStatus(STATUS_RETURNED);
        item.setUpdatedAt(now);
        lostItemMapper.updateById(item);

        return buildVO(rec, principalService.displayName(item.getUserId()),
                returnerUserId == null ? null : principalService.displayName(returnerUserId),
                principalService.displayName(confirmerId));
    }

    /** 查询某物品的归还记录，无记录时返回 null */
    @Override
    public ItemReturnVO getByItem(Long itemId) {
        ItemReturn rec = itemReturnMapper.selectOne(new LambdaQueryWrapper<ItemReturn>()
                .eq(ItemReturn::getItemId, itemId));
        if (rec == null) {
            return null;
        }
        return buildVO(rec, principalService.displayName(rec.getPublisherUserId()),
                rec.getReturnerUserId() == null ? null : principalService.displayName(rec.getReturnerUserId()),
                principalService.displayName(rec.getConfirmerUserId()));
    }

    /** 管理员：归还记录分页，keyword 按物品标题模糊匹配 */
    @Override
    public PageVO<ItemReturnVO> page(long page, long size, String keyword) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限操作");
        }
        long pageNo = page < 1 ? 1L : page;
        long pageSize = size < 1 ? 10L : Math.min(size, 100L);

        LambdaQueryWrapper<ItemReturn> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(ItemReturn::getItemTitle, keyword.trim());
        }
        wrapper.orderByDesc(ItemReturn::getConfirmTime).orderByDesc(ItemReturn::getId);

        Page<ItemReturn> p = itemReturnMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        return new PageVO<>(batchToVOs(p.getRecords()), p.getTotal(), p.getCurrent(), p.getSize());
    }

    // ---------------- 内部辅助 ----------------

    /** 取当前登录用户 id，未登录抛出 401 */
    private Long requireLogin() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录或令牌已失效");
        }
        return userId;
    }

    /** 单条组装 VO：把记录字段与三方昵称（发布者、领取人、确认人）拼装返回 */
    private ItemReturnVO buildVO(ItemReturn r, String publisherName, String returnerName, String confirmerName) {
        ItemReturnVO vo = new ItemReturnVO();
        vo.setId(r.getId());
        vo.setItemId(r.getItemId());
        vo.setItemTitle(r.getItemTitle());
        vo.setPublisherUserId(r.getPublisherUserId());
        vo.setPublisherName(publisherName);
        vo.setClaimId(r.getClaimId());
        vo.setReturnerUserId(r.getReturnerUserId());
        vo.setReturnerName(returnerName);
        vo.setConfirmerUserId(r.getConfirmerUserId());
        vo.setConfirmerName(confirmerName);
        vo.setReturnTime(r.getReturnTime());
        vo.setConfirmTime(r.getConfirmTime());
        vo.setMethod(r.getMethod());
        vo.setRemark(r.getRemark());
        vo.setCreatedAt(r.getCreatedAt());
        return vo;
    }

    /** 批量组装 VO：一次性收集涉及的用户 id 再查昵称，避免逐条查询 */
    private List<ItemReturnVO> batchToVOs(List<ItemReturn> records) {
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> userIds = new HashSet<>();
        records.forEach(r -> {
            if (r.getPublisherUserId() != null) userIds.add(r.getPublisherUserId());
            if (r.getReturnerUserId() != null) userIds.add(r.getReturnerUserId());
            if (r.getConfirmerUserId() != null) userIds.add(r.getConfirmerUserId());
        });
        Map<Long, String> names = userIds.isEmpty() ? Collections.emptyMap()
                : principalService.resolveDisplayNames(userIds);
        return records.stream()
                .map(r -> buildVO(r, names.get(r.getPublisherUserId()),
                        r.getReturnerUserId() == null ? null : names.get(r.getReturnerUserId()),
                        names.get(r.getConfirmerUserId())))
                .collect(Collectors.toList());
    }
}