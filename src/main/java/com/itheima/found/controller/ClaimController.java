package com.itheima.found.controller;

import com.itheima.found.common.Result;
import com.itheima.found.dto.AuditDTO;
import com.itheima.found.dto.ClaimDTO;
import com.itheima.found.service.ClaimService;
import com.itheima.found.vo.ClaimVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 认领申请接口：提交申请、发布者 / 管理员审核、我的申请、物品申请列表与管理端分页流水。
 * <p>
 * 未使用类级 @RequestMapping，方法级路径即完整路径，便于把认领相关接口
 * 挂到 /api/items/{itemId} 与 /api/claims 两类资源路径下。
 */
@Tag(name = "认领申请与审核", description = "认领申请的提交、审核、我的申请与物品申请列表")
@RestController
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    @Operation(summary = "提交认领申请", description = "登录用户对他人发布的物品提交认领，reason 必填；同一用户对同一物品不可重复申请（已拒绝的除外，可补充理由重提）")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/api/items/{itemId}/claims")
    public Result<ClaimVO> submit(@Parameter(description = "物品信息ID") @PathVariable Long itemId,
                                  @RequestBody @Valid ClaimDTO dto) {
        return Result.success(claimService.submit(itemId, dto));
    }

    @Operation(summary = "审核认领申请", description = "status=1 通过（物品变为已认领，其余待审核申请自动拒绝）/ 2 拒绝（物品保持待认领）；仅发布者或管理员")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/api/claims/{id}/audit")
    public Result<ClaimVO> audit(@Parameter(description = "认领申请ID") @PathVariable Long id,
                                 @RequestBody @Valid AuditDTO dto) {
        return Result.success(claimService.audit(id, dto));
    }

    @Operation(summary = "我的认领申请", description = "当前登录用户提交的全部认领申请")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/api/claims/my")
    public Result<List<ClaimVO>> listMine() {
        return Result.success(claimService.listMine());
    }

    @Operation(summary = "某物品的认领申请列表", description = "仅物品发布者或管理员可查看")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/api/items/{itemId}/claims")
    public Result<List<ClaimVO>> listByItem(@Parameter(description = "物品信息ID") @PathVariable Long itemId) {
        return Result.success(claimService.listByItem(itemId));
    }

    @Operation(summary = "管理员：认领申请分页流水",
            description = "按申请时间倒序返回全部认领申请，含申请人、审核人、物品标题等；"
                    + "status 可选（0 待审核 / 1 通过 / 2 拒绝）；keyword 模糊匹配物品标题或申请理由。")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/api/admin/claims")
    public Result<com.itheima.found.common.PageVO<ClaimVO>> adminPage(@Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") long page,
                                                                      @Parameter(description = "每页条数，默认10，最大100") @RequestParam(defaultValue = "10") long size,
                                                                      @Parameter(description = "申请状态：0 待审核 / 1 通过 / 2 拒绝") @RequestParam(required = false) Integer status,
                                                                      @Parameter(description = "关键词（物品标题或申请理由）") @RequestParam(required = false) String keyword) {
        return Result.success(claimService.adminPage(page, size, status, keyword));
    }
}