package com.itheima.found.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 归还记录表实体：item_return。
 * <p>
 * 记录物品确认归还 / 找回的完整信息，便于管理员追溯与纠纷调解。
 * 冗余 item_title / publisher_user_id，即使物品被逻辑删除也能还原当时信息。
 */
@Data
@TableName("item_return")
public class ItemReturn {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 物品ID，关联 lost_item.id（唯一：一件物品最多一条归还记录） */
    private Long itemId;

    /** 物品标题（冗余，便于物品删除后仍可追溯） */
    private String itemTitle;

    /** 发布人用户ID（冗余） */
    private Long publisherUserId;

    /** 关联的认领申请ID（无认领直接找回时为 null） */
    private Long claimId;

    /** 归还人用户ID（认领人；发布者自行找回时为 null） */
    private Long returnerUserId;

    /** 确认人用户ID（发布者本人或管理员） */
    private Long confirmerUserId;

    /** 实际归还/找回时间（发布者填写，可选） */
    private LocalDateTime returnTime;

    /** 确认入库时间（系统记录） */
    private LocalDateTime confirmTime;

    /** 归还方式：线下交付 / 邮寄 / 其他（可选） */
    private String method;

    /** 备注 / 凭证描述（可选） */
    private String remark;

    /** 记录创建时间（与确认入库时间一致） */
    private LocalDateTime createdAt;
}