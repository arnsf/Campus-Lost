package com.itheima.found.controller;

import com.itheima.found.annotation.PublicApi;
import com.itheima.found.common.Result;
import com.itheima.found.dto.CategoryDTO;
import com.itheima.found.entity.Category;
import com.itheima.found.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 分类接口：公开的分类查询，以及管理员的新增 / 修改 / 删除。
 * <p>
 * 管理员操作在 Service 层校验角色，非管理员调用会返回 403。
 */
@Tag(name = "分类管理", description = "物品分类查询（公开）与管理员增删改")
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @Operation(summary = "启用中的分类列表", description = "公开接口，返回 status=1 的分类，按 sort、id 升序，供发布/搜索下拉使用")
    @PublicApi
    @GetMapping
    public Result<List<Category>> listEnabled() {
        return Result.success(categoryService.listEnabled());
    }

    @Operation(summary = "全部分类（管理员）", description = "含停用分类，供管理页使用")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/all")
    public Result<List<Category>> listAll() {
        return Result.success(categoryService.listAll());
    }

    @Operation(summary = "新增分类（管理员）", description = "名称唯一；sort 默认 0，status 默认 1")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public Result<Category> create(@RequestBody @Valid CategoryDTO dto) {
        return Result.success(categoryService.create(dto));
    }

    @Operation(summary = "修改分类（管理员）", description = "名称必填；sort / status 传 null 时保持原值")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Result<Category> update(@Parameter(description = "分类ID") @PathVariable Long id,
                                   @RequestBody @Valid CategoryDTO dto) {
        return Result.success(categoryService.update(id, dto));
    }

    @Operation(summary = "删除分类（管理员）", description = "分类下存在未删除的物品信息时不可删除")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@Parameter(description = "分类ID") @PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }
}