package com.itheima.found.dto;

import lombok.Data;

/**
 * 失物/招领信息分页搜索入参
 */
@Data
public class ItemQueryDTO {

    /** 类型：1 失物 / 2 招领 */
    private Integer type;

    /** 关键词：匹配标题 / 地点 / 描述 */
    private String keyword;

    private Long categoryId;

    /** 状态：0 待认领 / 1 已认领 / 2 已关闭 */
    private Integer status;

    /** 页码，默认 1 */
    private Long page = 1L;

    /** 每页条数，默认 10，最大 100 */
    private Long size = 10L;
}
