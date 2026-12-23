package com.itheima.found.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言表实体：comment
 */
@Data
@TableName("comment")
public class Comment {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属物品，关联 lost_item.id */
    private Long itemId;

    /** 留言人，关联 sys_user.id */
    private Long userId;

    private String content;

    /** 父留言ID，支撑发布者回复 */
    private Long parentId;

    private LocalDateTime createdAt;
}
