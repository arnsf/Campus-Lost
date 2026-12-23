package com.itheima.found.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 认领申请视图
 */
@Data
public class ClaimVO {

    private Long id;
    private Long itemId;
    private String itemTitle;
    private Long claimUserId;
    private String claimUserName;
    private String reason;
    private Integer status;
    private Long auditUserId;
    private String auditUserName;
    private LocalDateTime auditTime;
    private String rejectReason;
    private LocalDateTime createdAt;
}
