package com.itheima.found.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图片表实体：item_image。
 * <p>
 * 一件物品可有多张图片，url 只存 /upload/ 开头的相对路径，
 * sort 用于控制展示顺序（0 为第一张，即列表封面图）。
 */
@Data
@TableName("item_image")
public class ItemImage {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属物品，关联 lost_item.id */
    private Long itemId;

    /** 图片访问路径（本地存储目录） */
    private String url;

    /** 展示顺序 */
    private Integer sort;

    /** 创建时间 */
    private LocalDateTime createdAt;
}