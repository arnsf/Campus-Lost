package com.itheima.found.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 留言表实体：comment。
 * <p>
 * 通过 parent_id 支持一层回复：parent_id 为空是普通留言，
 * 非空表示对某条留言的回复（发布者回复也走该字段）。
 */
@Data
@TableName("comment")
public class Comment {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属物品，关联 lost_item.id */
    private Long itemId;

    /** 留言人，关联 sys_user.id */
    private Long userId;

    /** 留言内容 */
    private String content;

    /** 父留言ID，支撑发布者回复 */
    private Long parentId;

    /** 留言时间 */
    private LocalDateTime createdAt;
}