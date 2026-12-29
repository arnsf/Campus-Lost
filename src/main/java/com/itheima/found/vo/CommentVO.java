package com.itheima.found.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言视图：留言内容与留言人昵称，并用 isPublisher 标记发布者身份。
 */
@Schema(description = "留言视图")
@Data
public class CommentVO {

    @Schema(description = "留言ID")
    private Long id;

    @Schema(description = "所属物品ID")
    private Long itemId;

    @Schema(description = "留言人用户ID")
    private Long userId;

    @Schema(description = "留言人昵称")
    private String nickname;

    @Schema(description = "留言内容")
    private String content;

    @Schema(description = "父留言ID（回复时有值）")
    private Long parentId;

    @Schema(description = "留言时间")
    private LocalDateTime createdAt;

    @Schema(description = "是否为该物品发布者所留（前端据此显示「发布者」标识）")
    private Boolean isPublisher;
}