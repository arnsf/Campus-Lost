package com.itheima.found.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 失物/招领信息表实体：lost_item
 */
@Data
@TableName("lost_item")
public class LostItem {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发布人，关联 sys_user.id */
    private Long userId;

    /** 类型：1 失物（寻物启事）/ 2 招领（失物招领） */
    private Integer type;

    private String title;

    private String description;

    /** 分类，关联 category.id */
    private Long categoryId;

    /** 丢失/拾获地点 */
    private String location;

    /** 丢失/拾获时间 */
    private LocalDateTime eventTime;

    /** 状态：0 待认领 / 1 已认领 / 2 已关闭 / 3 已归还 */
    private Integer status;

    private String contact;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /** 逻辑删除：0 未删 / 1 已删 */
    @TableLogic
    private Integer deleted;
}
