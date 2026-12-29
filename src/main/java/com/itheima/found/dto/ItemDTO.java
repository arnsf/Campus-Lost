package com.itheima.found.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 发布 / 修改失物招领信息入参。
 * <p>
 * 图片通过先调上传接口拿到相对路径，再以列表形式传入；修改时
 * imageUrls 为 null 表示不改图片、空列表表示清空、非空表示整体替换。
 */
@Schema(description = "发布 / 修改失物招领信息入参")
@Data
public class ItemDTO {

    @Schema(description = "类型：1 失物（寻物启事）/ 2 招领（失物招领）", example = "1")
    @NotNull(message = "类型不能为空")
    @Min(value = 1, message = "类型不正确")
    @Max(value = 2, message = "类型不正确")
    private Integer type;

    @Schema(description = "标题", example = "黑色双肩包")
    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题长度不能超过100个字符")
    private String title;

    @Schema(description = "详细描述")
    @Size(max = 5000, message = "描述长度过长")
    private String description;

    @Schema(description = "分类ID（取自 /api/categories）", example = "3")
    @NotNull(message = "分类不能为空")
    private Long categoryId;

    @Schema(description = "丢失 / 拾获地点", example = "图书馆三楼")
    @NotBlank(message = "地点不能为空")
    @Size(max = 100, message = "地点长度不能超过100个字符")
    private String location;

    @Schema(description = "丢失 / 拾获时间，ISO 格式 yyyy-MM-dd'T'HH:mm:ss", example = "2026-12-20T10:30:00")
    private LocalDateTime eventTime;

    @Schema(description = "联系方式", example = "13800000001")
    @Size(max = 100, message = "联系方式长度不能超过100个字符")
    private String contact;

    @Schema(description = "图片访问路径列表（先调 /api/upload 获取）。修改时：null=不修改图片，[]=清空，非空=整体替换；最多9张")
    @Size(max = 9, message = "最多上传9张图片")
    private List<String> imageUrls;
}