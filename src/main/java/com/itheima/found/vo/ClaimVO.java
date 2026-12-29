package com.itheima.found.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 认领申请视图：申请字段 + 物品标题 + 申请人、审核人昵称，供列表与流水展示。
 */
@Schema(description = "认领申请视图")
@Data
public class ClaimVO {

    @Schema(description = "申请ID")
    private Long id;

    @Schema(description = "物品信息ID")
    private Long itemId;

    @Schema(description = "物品标题")
    private String itemTitle;

    @Schema(description = "申请人用户ID")
    private Long claimUserId;

    @Schema(description = "申请人昵称")
    private String claimUserName;

    @Schema(description = "认领理由")
    private String reason;

    @Schema(description = "申请状态：0 待审核 / 1 通过 / 2 拒绝")
    private Integer status;

    @Schema(description = "审核人用户ID")
    private Long auditUserId;

    @Schema(description = "审核人昵称")
    private String auditUserName;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "拒绝原因（拒绝时记录）")
    private String rejectReason;

    @Schema(description = "申请时间")
    private LocalDateTime createdAt;
}