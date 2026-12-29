package com.itheima.found.service;

import com.itheima.found.dto.CommentDTO;
import com.itheima.found.vo.CommentVO;

/**
 * 留言业务：发表留言 / 回复与删除留言。
 */
public interface CommentService {

    /** 发表留言或回复：parentId 非空时校验父留言属于同一物品 */
    CommentVO add(Long itemId, CommentDTO dto);

    /** 删除留言：本人或管理员可删，连带删除其直接回复 */
    void delete(Long commentId);
}