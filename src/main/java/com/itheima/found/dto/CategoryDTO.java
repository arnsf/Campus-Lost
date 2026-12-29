package com.itheima.found.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增 / 修改分类入参：新增时 sort、status 可省略（取默认值），
 * 修改时传 null 的字段保持原值不变。
 */
@Schema(description = "新增 / 修改分类入参")
@Data
public class CategoryDTO {

    @Schema(description = "分类名称", example = "电子设备")
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称长度不能超过50个字符")
    private String name;

    @Schema(description = "展示排序：新增时为空默认 0；修改时为空保持原值", example = "1")
    @Min(value = 0, message = "排序不能小于0")
    private Integer sort;

    @Schema(description = "状态：1 启用 / 0 停用；新增时为空默认 1；修改时为空保持原值", example = "1")
    @Min(value = 0, message = "状态不正确")
    @Max(value = 1, message = "状态不正确")
    private Integer status;
}