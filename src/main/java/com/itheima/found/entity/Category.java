package com.itheima.found.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 物品分类表实体：category
 */
@Schema(description = "物品分类")
@Data
@TableName("category")
public class Category {

    @Schema(description = "分类ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "展示排序（越小越靠前）")
    private Integer sort;

    @Schema(description = "状态：1 启用 / 0 停用")
    private Integer status;
}
