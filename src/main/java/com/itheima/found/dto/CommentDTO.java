package com.itheima.found.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发表留言 / 回复入参：content 为留言内容，parentId 非空时表示回复某条留言。
 */
@Schema(description = "发表留言 / 回复入参")
@Data
public class CommentDTO {

    @Schema(description = "留言内容", example = "请问是在哪里捡到的？")
    @NotBlank(message = "留言内容不能为空")
    @Size(max = 500, message = "留言内容长度不能超过500个字符")
    private String content;

    @Schema(description = "父留言ID：回复时传，普通留言不传")
    private Long parentId;
}