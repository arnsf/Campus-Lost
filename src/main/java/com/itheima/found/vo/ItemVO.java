package com.itheima.found.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 失物 / 招领信息列表项：物品主体字段 + 分类名、发布者昵称、封面图。
 */
@Schema(description = "失物/招领信息列表项")
@Data
public class ItemVO {

    @Schema(description = "信息ID")
    private Long id;

    @Schema(description = "类型：1 失物 / 2 招领")
    private Integer type;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "详细描述")
    private String description;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "丢失 / 拾获地点")
    private String location;

    @Schema(description = "丢失 / 拾获时间")
    private LocalDateTime eventTime;

    @Schema(description = "状态：0 待认领 / 1 已认领 / 2 已关闭 / 3 已归还")
    private Integer status;

    @Schema(description = "联系方式")
    private String contact;

    @Schema(description = "发布人用户ID")
    private Long userId;

    @Schema(description = "发布人昵称")
    private String publisherName;

    @Schema(description = "发布时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    @Schema(description = "封面图访问路径（该信息第一张图片的相对路径，无图片为 null）")
    private String coverUrl;

    @Schema(description = "逻辑删除标记：0 未删 / 1 已删（仅管理员物品列表可能返回 1，普通接口恒为 0）")
    private Integer deleted;
}