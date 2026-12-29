package com.itheima.found.controller;

import com.itheima.found.annotation.PublicApi;
import com.itheima.found.common.PageVO;
import com.itheima.found.common.Result;
import com.itheima.found.dto.ReturnDTO;
import com.itheima.found.service.ReturnService;
import com.itheima.found.vo.ItemReturnVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 归还记录接口：发布者 / 管理员确认归还、按物品查询归还记录与管理端分页流水。
 * <p>
 * 确认归还支持两种路径：基于已通过的认领申请（认领人即归还人），
 * 或不传认领申请视为发布者自行找回。
 */
@Tag(name = "归还记录", description = "物品确认归还、归还记录查询与管理员归还流水")
@RestController
@RequiredArgsConstructor
public class ReturnController {

    private final ReturnService returnService;

    @Operation(summary = "确认归还/找回",
            description = "发布者本人或管理员确认物品已归还/找回，物品状态流转为「已归还」(3)。"
                    + "支持两种路径：传 claimId 基于已通过的认领申请确认（归还人为认领人）；"
                    + "不传 claimId 视为发布者自行找回。已关闭/已归还的物品不可确认。")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/api/items/{id}/return")
    public Result<ItemReturnVO> confirmReturn(@Parameter(description = "物品信息ID") @PathVariable Long id,
                                              @RequestBody @Valid ReturnDTO dto) {
        return Result.success(returnService.confirmReturn(id, dto));
    }

    @Operation(summary = "查询某物品的归还记录",
            description = "公开接口。物品详情页展示「已归还」信息用；未归还时 data 为 null")
    @PublicApi
    @GetMapping("/api/items/{id}/return")
    public Result<ItemReturnVO> getByItem(@Parameter(description = "物品信息ID") @PathVariable Long id) {
        return Result.success(returnService.getByItem(id));
    }

    @Operation(summary = "管理员：归还记录分页流水",
            description = "按确认时间倒序返回全部归还记录，含发布人、归还人、确认人、物品标题、时间等，"
                    + "便于管理员追溯与调解。keyword 模糊匹配物品标题。")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/api/admin/returns")
    public Result<PageVO<ItemReturnVO>> page(@Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") long page,
                                             @Parameter(description = "每页条数，默认10，最大100") @RequestParam(defaultValue = "10") long size,
                                             @Parameter(description = "物品标题关键词（选填）") @RequestParam(required = false) String keyword) {
        return Result.success(returnService.page(page, size, keyword));
    }
}