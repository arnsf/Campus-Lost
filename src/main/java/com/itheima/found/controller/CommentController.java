package com.itheima.found.controller;

import com.itheima.found.common.Result;
import com.itheima.found.dto.CommentDTO;
import com.itheima.found.service.CommentService;
import com.itheima.found.vo.CommentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 留言接口：在物品详情下发表留言 / 回复，以及删除留言。
 * <p>
 * 留言按「物品 + 父留言ID」组织，发布者回复走同一个发表接口，
 * 由返回的 isPublisher 标识前端展示「发布者」标签。
 */
@Tag(name = "留言/评论", description = "发表留言、发布者回复与删除留言")
@RestController
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @Operation(summary = "发表留言/回复", description = "登录用户可留言；带 parentId 即为回复（发布者回复走同一接口，返回 isPublisher 标识）")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/api/items/{itemId}/comments")
    public Result<CommentVO> add(@Parameter(description = "物品信息ID") @PathVariable Long itemId,
                                 @RequestBody @Valid CommentDTO dto) {
        return Result.success(commentService.add(itemId, dto));
    }

    @Operation(summary = "删除留言", description = "本人或管理员可删除；连带删除其直接回复")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/api/comments/{id}")
    public Result<Void> delete(@Parameter(description = "留言ID") @PathVariable Long id) {
        commentService.delete(id);
        return Result.success();
    }
}