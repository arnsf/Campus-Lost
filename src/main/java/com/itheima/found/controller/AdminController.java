package com.itheima.found.controller;

import com.itheima.found.common.PageVO;
import com.itheima.found.common.Result;
import com.itheima.found.service.LostItemService;
import com.itheima.found.vo.ItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理员查询接口：不使用类级 @RequestMapping，方法级路径即为完整路径，
 * 避免 /api/admin/** 被拼接到 /api/items 前缀下。
 */
@Tag(name = "管理员查询", description = "管理员追溯用查询接口（含已删除物品等）")
@RestController
@RequiredArgsConstructor
public class AdminController {

    private final LostItemService lostItemService;

    @Operation(summary = "管理员：物品分页（含已删除）",
            description = "管理员追溯用，可查询已被发布者逻辑删除的物品。deleted：null 全部 / 0 未删 / 1 已删；"
                    + "keyword 模糊匹配标题/地点/描述；按发布时间倒序。返回 ItemVO 含 deleted 标记。")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/api/admin/items")
    public Result<PageVO<ItemVO>> adminItems(@Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") long page,
                                             @Parameter(description = "每页条数，默认10，最大100") @RequestParam(defaultValue = "10") long size,
                                             @Parameter(description = "类型：1 失物 / 2 招领") @RequestParam(required = false) Integer type,
                                             @Parameter(description = "状态：0 待认领 / 1 已认领 / 2 已关闭 / 3 已归还") @RequestParam(required = false) Integer status,
                                             @Parameter(description = "删除标记：null 全部 / 0 未删 / 1 已删") @RequestParam(required = false) Integer deleted,
                                             @Parameter(description = "关键词（标题/地点/描述）") @RequestParam(required = false) String keyword) {
        return Result.success(lostItemService.adminPage(type, status, deleted, keyword, page, size));
    }
}
