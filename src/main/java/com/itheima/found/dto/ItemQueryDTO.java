package com.itheima.found.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 失物 / 招领信息分页搜索入参：类型、关键词、分类、状态组合过滤，
 * 页码与每页条数不传时取默认值（1 / 10），每页最多 100 条。
 */
@Schema(description = "失物/招领信息分页搜索入参")
@Data
public class ItemQueryDTO {

    @Schema(description = "类型：1 失物 / 2 招领")
    private Integer type;

    @Schema(description = "关键词：模糊匹配标题 / 地点 / 描述")
    private String keyword;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "状态：0 待认领 / 1 已认领 / 2 已关闭 / 3 已归还")
    private Integer status;

    @Schema(description = "页码，从 1 开始，默认 1", example = "1")
    private Long page = 1L;

    @Schema(description = "每页条数，默认 10，最大 100", example = "10")
    private Long size = 10L;
}