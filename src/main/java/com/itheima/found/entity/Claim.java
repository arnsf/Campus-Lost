package com.itheima.found.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 认领申请表实体：claim。
 * <p>
 * 一条记录代表某个用户对某件物品的一次认领申请，被拒绝后可补充理由重新申请，
 * 因此 (item_id, claim_user_id) 在库中唯一。
 */
@Data
@TableName("claim")
public class Claim {

    /** 主键 */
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

    /** 审核时间 */
    private LocalDateTime auditTime;

    /** 拒绝原因 */
    private String rejectReason;

    /** 申请时间（重新申请时刷新为最新提交时间） */
    private LocalDateTime createdAt;
}