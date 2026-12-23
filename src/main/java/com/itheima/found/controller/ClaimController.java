package com.itheima.found.controller;

import com.itheima.found.common.Result;
import com.itheima.found.dto.AuditDTO;
import com.itheima.found.dto.ClaimDTO;
import com.itheima.found.service.ClaimService;
import com.itheima.found.vo.ClaimVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    /** 提交认领申请 */
    @PostMapping("/api/items/{itemId}/claims")
    public Result<ClaimVO> submit(@PathVariable Long itemId, @RequestBody @Valid ClaimDTO dto) {
        return Result.success(claimService.submit(itemId, dto));
    }

    /** 审核认领申请（发布者 / 管理员） */
    @PutMapping("/api/claims/{id}/audit")
    public Result<ClaimVO> audit(@PathVariable Long id, @RequestBody @Valid AuditDTO dto) {
        return Result.success(claimService.audit(id, dto));
    }

    /** 我的认领申请（登录用户） */
    @GetMapping("/api/claims/my")
    public Result<List<ClaimVO>> listMine() {
        return Result.success(claimService.listMine());
    }

    /** 某物品的认领申请列表（发布者 / 管理员） */
    @GetMapping("/api/items/{itemId}/claims")
    public Result<List<ClaimVO>> listByItem(@PathVariable Long itemId) {
        return Result.success(claimService.listByItem(itemId));
    }
}
