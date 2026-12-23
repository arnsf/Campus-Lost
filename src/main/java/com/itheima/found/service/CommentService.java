package com.itheima.found.service;

import com.itheima.found.dto.CommentDTO;
import com.itheima.found.vo.CommentVO;

public interface CommentService {

    CommentVO add(Long itemId, CommentDTO dto);

    void delete(Long commentId);
}
