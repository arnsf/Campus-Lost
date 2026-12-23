package com.itheima.found.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.found.common.exception.BusinessException;
import com.itheima.found.dto.CommentDTO;
import com.itheima.found.entity.Comment;
import com.itheima.found.entity.LostItem;
import com.itheima.found.entity.SysUser;
import com.itheima.found.mapper.CommentMapper;
import com.itheima.found.mapper.LostItemMapper;
import com.itheima.found.mapper.SysUserMapper;
import com.itheima.found.service.CommentService;
import com.itheima.found.util.UserContext;
import com.itheima.found.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final LostItemMapper lostItemMapper;
    private final SysUserMapper sysUserMapper;

    @Override
    public CommentVO add(Long itemId, CommentDTO dto) {
        Long userId = requireLogin();
        LostItem item = lostItemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException(404, "信息不存在");
        }
        if (dto.getParentId() != null) {
            Comment parent = commentMapper.selectById(dto.getParentId());
            if (parent == null || !itemId.equals(parent.getItemId())) {
                throw new BusinessException(400, "回复的留言不存在");
            }
        }
        Comment comment = new Comment();
        comment.setItemId(itemId);
        comment.setUserId(userId);
        comment.setContent(dto.getContent().trim());
        comment.setParentId(dto.getParentId());
        comment.setCreatedAt(LocalDateTime.now());
        commentMapper.insert(comment);

        SysUser user = sysUserMapper.selectById(userId);
        CommentVO vo = new CommentVO();
        vo.setId(comment.getId());
        vo.setItemId(comment.getItemId());
        vo.setUserId(comment.getUserId());
        vo.setNickname(user == null ? null : (user.getNickname() != null ? user.getNickname() : user.getUsername()));
        vo.setContent(comment.getContent());
        vo.setParentId(comment.getParentId());
        vo.setCreatedAt(comment.getCreatedAt());
        vo.setIsPublisher(userId.equals(item.getUserId()));
        return vo;
    }

    @Override
    public void delete(Long commentId) {
        Long userId = requireLogin();
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException(404, "留言不存在");
        }
        if (!userId.equals(comment.getUserId()) && !UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限删除该留言");
        }
        // 连同其直接回复一起删除，避免出现孤儿回复
        commentMapper.delete(new LambdaQueryWrapper<Comment>().eq(Comment::getParentId, commentId));
        commentMapper.deleteById(commentId);
    }

    private Long requireLogin() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录或令牌已失效");
        }
        return userId;
    }
}
