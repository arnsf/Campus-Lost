package com.itheima.found.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 图片表实体：item_image
 */
@Data
@TableName("item_image")
public class ItemImage {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属物品，关联 lost_item.id */
    private Long itemId;

    /** 图片访问路径（本地存储目录） */
    private String url;

    /** 展示顺序 */
    private Integer sort;

    private LocalDateTime createdAt;
}
