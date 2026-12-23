package com.itheima.found.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言视图
 */
@Data
public class CommentVO {

    private Long id;
    private Long itemId;
    private Long userId;
    private String nickname;
    private String content;
    private Long parentId;
    private LocalDateTime createdAt;
}
