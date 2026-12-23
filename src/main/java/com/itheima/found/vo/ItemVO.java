package com.itheima.found.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 失物/招领信息列表项视图
 */
@Data
public class ItemVO {

    private Long id;
    private Integer type;
    private String title;
    private String description;
    private Long categoryId;
    private String categoryName;
    private String location;
    private LocalDateTime eventTime;
    private Integer status;
    private String contact;
    private Long userId;
    private String publisherName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
