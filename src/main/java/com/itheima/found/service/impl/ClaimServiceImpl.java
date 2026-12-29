package com.itheima.found.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.found.common.ErrorCode;
import com.itheima.found.common.PageVO;
import com.itheima.found.common.exception.BusinessException;
import com.itheima.found.dto.AuditDTO;
import com.itheima.found.dto.ClaimDTO;
import com.itheima.found.entity.Claim;
import com.itheima.found.entity.LostItem;
import com.itheima.found.mapper.ClaimMapper;
import com.itheima.found.mapper.LostItemMapper;
import com.itheima.found.service.ClaimService;
import com.itheima.found.service.PrincipalService;
import com.itheima.found.util.UserContext;
import com.itheima.found.vo.ClaimVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 认领业务实现：申请提交、审核流转与列表查询。
 * <p>
 * 审核通过是物品进入「已认领」的唯一入口，同时把该物品其余待审核申请自动拒绝；
 * 被拒绝的申请人可补充理由再次提交（复用同一条记录）。
 */
@Service
@RequiredArgsConstructor
public class ClaimServiceImpl implements ClaimService {

    private final ClaimMapper claimMapper;
    private final LostItemMapper lostItemMapper;
    private final PrincipalService principalService;

    /** 提交申请：不可认领自己发布的物品，物品需处于待认领状态 */
    @Override
    public ClaimVO submit(Long itemId, ClaimDTO dto) {
        Long userId = requireLogin();
        LostItem item = lostItemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException(404, "信息不存在");
        }
        if (userId.equals(item.getUserId())) {
            throw new BusinessException(400, "不能认领自己发布的信息");
        }
        if (item.getStatus() == null || item.getStatus() != 0) {
            throw new BusinessException(ErrorCode.ITEM_STATUS_NOT_ALLOWED, "该物品当前不可申请认领");
        }

        Claim existing = claimMapper.selectOne(new LambdaQueryWrapper<Claim>()
                .eq(Claim::getItemId, itemId)
                .eq(Claim::getClaimUserId, userId));
        LocalDateTime now = LocalDateTime.now();
        if (existing != null) {
            if (existing.getStatus() == null || existing.getStatus() != 2) {
                throw new BusinessException(ErrorCode.DUPLICATE_CLAIM, "您已提交过该物品的认领申请，请等待审核");
            }
            // 审核拒绝后补充理由再次申请：复用原记录，重新进入待审核
            claimMapper.update(null, new LambdaUpdateWrapper<Claim>()
                    .eq(Claim::getId, existing.getId())
                    .set(Claim::getReason, dto.getReason().trim())
                    .set(Claim::getStatus, 0)
                    .set(Claim::getAuditUserId, null)
                    .set(Claim::getAuditTime, null)
                    .set(Claim::getRejectReason, null)
                    .set(Claim::getCreatedAt, now));
            existing.setReason(dto.getReason().trim());
            existing.setStatus(0);
            existing.setAuditUserId(null);
            existing.setAuditTime(null);
            existing.setRejectReason(null);
            existing.setCreatedAt(now);
            return buildVO(existing, item.getTitle(), displayName(userId), null);
        }

        Claim claim = new Claim();
        claim.setItemId(itemId);
        claim.setClaimUserId(userId);
        claim.setReason(dto.getReason().trim());
        claim.setStatus(0);
        claim.setCreatedAt(now);
        try {
            claimMapper.insert(claim);
        } catch (DuplicateKeyException e) {
            // 数据库唯一约束兜底：并发重复提交
            throw new BusinessException(ErrorCode.DUPLICATE_CLAIM, "您已提交过该物品的认领申请，请等待审核");
        }
        return buildVO(claim, item.getTitle(), displayName(userId), null);
    }

    /** 审核申请：通过则物品转已认领并批量拒绝其余申请，拒绝则物品保持待认领 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ClaimVO audit(Long claimId, AuditDTO dto) {
        Long auditorId = requireLogin();
        Claim claim = claimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException(404, "认领申请不存在");
        }
        LostItem item = lostItemMapper.selectById(claim.getItemId());
        if (item == null) {
            throw new BusinessException(404, "信息不存在");
        }
        if (!auditorId.equals(item.getUserId()) && !UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限审核该申请");
        }
        if (claim.getStatus() == null || claim.getStatus() != 0) {
            throw new BusinessException(400, "该申请已审核，不能重复审核");
        }
        if (item.getStatus() == null || item.getStatus() != 0) {
            throw new BusinessException(ErrorCode.ITEM_STATUS_NOT_ALLOWED, "该物品当前不可审核");
        }

        LocalDateTime now = LocalDateTime.now();
        if (dto.getStatus() == 1) {
            // 通过：申请变通过 → 物品变已认领 → 其余待审核申请批量拒绝
            claim.setStatus(1);
            claim.setAuditUserId(auditorId);
            claim.setAuditTime(now);
            claimMapper.updateById(claim);

            item.setStatus(1);
            item.setUpdatedAt(now);
            lostItemMapper.updateById(item);

            claimMapper.update(null, new LambdaUpdateWrapper<Claim>()
                    .eq(Claim::getItemId, item.getId())
                    .ne(Claim::getId, claim.getId())
                    .eq(Claim::getStatus, 0)
                    .set(Claim::getStatus, 2)
                    .set(Claim::getAuditUserId, auditorId)
                    .set(Claim::getAuditTime, now)
                    .set(Claim::getRejectReason, "该物品已被他人认领"));
        } else {
            // 拒绝：物品保持待认领，申请人可补充理由后重新申请
            claim.setStatus(2);
            claim.setAuditUserId(auditorId);
            claim.setAuditTime(now);
            claim.setRejectReason(StringUtils.hasText(dto.getRejectReason())
                    ? dto.getRejectReason().trim() : "审核未通过");
            claimMapper.updateById(claim);
        }

        Claim updated = claimMapper.selectById(claimId);
        return buildVO(updated, item.getTitle(), displayName(updated.getClaimUserId()),
                displayName(auditorId));
    }

    /** 某物品的申请列表：仅发布者或管理员可查看 */
    @Override
    public List<ClaimVO> listByItem(Long itemId) {
        Long userId = requireLogin();
        LostItem item = lostItemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException(404, "信息不存在");
        }
        if (!userId.equals(item.getUserId()) && !UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限查看该信息的认领申请");
        }
        List<Claim> claims = claimMapper.selectList(new LambdaQueryWrapper<Claim>()
                .eq(Claim::getItemId, itemId)
                .orderByDesc(Claim::getCreatedAt)
                .orderByDesc(Claim::getId));
        return toVOs(claims);
    }

    /** 我的认领申请：按提交时间倒序，方便查看最新进度 */
    @Override
    public List<ClaimVO> listMine() {
        Long userId = requireLogin();
        List<Claim> claims = claimMapper.selectList(new LambdaQueryWrapper<Claim>()
                .eq(Claim::getClaimUserId, userId)
                .orderByDesc(Claim::getCreatedAt)
                .orderByDesc(Claim::getId));
        return toVOs(claims);
    }

    /** 管理员分页：按状态筛选，关键词同时匹配物品标题与申请理由 */
    @Override
    public PageVO<ClaimVO> adminPage(long page, long size, Integer status, String keyword) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限操作");
        }
        long pageNo = page < 1 ? 1L : page;
        long pageSize = size < 1 ? 10L : Math.min(size, 100L);

        LambdaQueryWrapper<Claim> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Claim::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            // 按物品标题模糊匹配出 itemIds，与申请理由模糊 OR
            List<Long> itemIds = lostItemMapper.selectList(new LambdaQueryWrapper<LostItem>()
                            .like(LostItem::getTitle, kw)).stream()
                    .map(LostItem::getId).collect(Collectors.toList());
            wrapper.and(w -> {
                w.like(Claim::getReason, kw);
                if (!itemIds.isEmpty()) {
                    w.or().in(Claim::getItemId, itemIds);
                }
            });
        }
        wrapper.orderByDesc(Claim::getCreatedAt).orderByDesc(Claim::getId);

        Page<Claim> p = claimMapper.selectPage(new Page<>(pageNo, pageSize), wrapper);
        return new PageVO<>(toVOs(p.getRecords()), p.getTotal(), p.getCurrent(), p.getSize());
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

    /** 查询用户展示名，用户不存在时返回 null */
    private String displayName(Long userId) {
        return userId == null ? null : principalService.displayName(userId);
    }

    /** 单条组装 VO：申请字段 + 物品标题 + 申请人与审核人昵称 */
    private ClaimVO buildVO(Claim c, String itemTitle, String claimUserName, String auditUserName) {
        ClaimVO vo = new ClaimVO();
        vo.setId(c.getId());
        vo.setItemId(c.getItemId());
        vo.setItemTitle(itemTitle);
        vo.setClaimUserId(c.getClaimUserId());
        vo.setClaimUserName(claimUserName);
        vo.setReason(c.getReason());
        vo.setStatus(c.getStatus());
        vo.setAuditUserId(c.getAuditUserId());
        vo.setAuditUserName(auditUserName);
        vo.setAuditTime(c.getAuditTime());
        vo.setRejectReason(c.getRejectReason());
        vo.setCreatedAt(c.getCreatedAt());
        return vo;
    }

    /** 批量组装 VO：物品标题与用户昵称一次性批量查询 */
    private List<ClaimVO> toVOs(List<Claim> claims) {
        if (claims == null || claims.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> itemIds = claims.stream().map(Claim::getItemId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Set<Long> userIds = new HashSet<>();
        claims.forEach(c -> {
            if (c.getClaimUserId() != null) {
                userIds.add(c.getClaimUserId());
            }
            if (c.getAuditUserId() != null) {
                userIds.add(c.getAuditUserId());
            }
        });
        Map<Long, String> itemTitles = itemIds.isEmpty() ? Collections.emptyMap()
                : lostItemMapper.selectBatchIds(itemIds).stream()
                .collect(Collectors.toMap(LostItem::getId, LostItem::getTitle));
        Map<Long, String> userNames = userIds.isEmpty() ? Collections.emptyMap()
                : principalService.resolveDisplayNames(userIds);
        return claims.stream()
                .map(c -> buildVO(c, itemTitles.get(c.getItemId()),
                        userNames.get(c.getClaimUserId()), userNames.get(c.getAuditUserId())))
                .collect(Collectors.toList());
    }
}