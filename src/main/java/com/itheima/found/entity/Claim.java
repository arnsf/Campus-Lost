package com.itheima.found.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 认领申请表实体：claim
 */
@Data
@TableName("claim")
public class Claim {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 目标物品，关联 lost_item.id */
    private Long itemId;

    /** 申请人，关联 sys_user.id */
    private Long claimUserId;

    /** 认领理由（凭证描述） */
    private String reason;

    /** 状态：0 待审核 / 1 通过 / 2 拒绝 */
    private Integer status;

    /** 审核人（发布者或管理员） */
    private Long auditUserId;

    private LocalDateTime auditTime;

    /** 拒绝原因 */
    private String rejectReason;

    private LocalDateTime createdAt;
}
