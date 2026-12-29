package com.itheima.found.controller;

import com.itheima.found.annotation.PublicApi;
import com.itheima.found.common.PageVO;
import com.itheima.found.common.Result;
import com.itheima.found.dto.ItemDTO;
import com.itheima.found.dto.ItemQueryDTO;
import com.itheima.found.service.LostItemService;
import com.itheima.found.vo.ItemDetailVO;
import com.itheima.found.vo.ItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 失物 / 招领信息接口：发布、搜索分页、详情、修改、关闭与逻辑删除。
 * <p>
 * 搜索分页与详情为公开接口，其余需登录；修改 / 关闭 / 删除仅发布者本人或管理员可操作。
 */
@Tag(name = "失物/招领信息", description = "失物/招领信息的发布、修改、删除、关闭、搜索分页与详情")
@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {

    private final LostItemService lostItemService;

    @Operation(summary = "发布失物/招领信息", description = "登录用户发布，状态默认 0 待认领；可携带已上传的图片路径列表 imageUrls")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public Result<ItemVO> create(@RequestBody @Valid ItemDTO dto) {
        return Result.success(lostItemService.create(dto));
    }

    @Operation(summary = "分页组合搜索", description = "按类型、关键词（标题/地点/描述）、分类、状态组合检索，分页返回；公开接口")
    @PublicApi
    @GetMapping
    public Result<PageVO<ItemVO>> page(@ParameterObject ItemQueryDTO query) {
        return Result.success(lostItemService.page(query));
    }

    @Operation(summary = "信息详情", description = "返回信息详情，含图片列表（images）与留言列表（comments）；公开接口")
    @PublicApi
    @GetMapping("/{id}")
    public Result<ItemDetailVO> detail(@Parameter(description = "信息ID") @PathVariable Long id) {
        return Result.success(lostItemService.detail(id));
    }

    @Operation(summary = "修改信息", description = "仅发布者本人或管理员可修改；imageUrls 为 null 不改图片、[] 清空、非空整体替换")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Result<ItemVO> update(@Parameter(description = "信息ID") @PathVariable Long id,
                                 @RequestBody @Valid ItemDTO dto) {
        return Result.success(lostItemService.update(id, dto));
    }

    @Operation(summary = "关闭/下架信息",
            description = "仅发布者本人或管理员可操作。物品状态由「待认领」变为「已关闭」，"
                    + "该物品下所有待审核的认领申请一并置为拒绝（原因：物品已被关闭）。已认领或已关闭的信息不可再关闭。")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}/close")
    public Result<ItemVO> close(@Parameter(description = "信息ID") @PathVariable Long id) {
        return Result.success(lostItemService.close(id));
    }

    @Operation(summary = "删除信息（逻辑删除）", description = "仅发布者本人或管理员可删除；关联图片记录与文件一并清理")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "信息ID") @PathVariable Long id) {
        lostItemService.delete(id);
        return Result.success();
    }
}