package com.itheima.found.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 归还记录视图：记录字段 + 发布者、领取人、确认人三方昵称。
 */
@Schema(description = "归还记录视图")
@Data
public class ItemReturnVO {

    @Schema(description = "归还记录ID")
    private Long id;

    @Schema(description = "物品信息ID")
    private Long itemId;

    @Schema(description = "物品标题")
    private String itemTitle;

    @Schema(description = "发布人用户ID")
    private Long publisherUserId;

    @Schema(description = "发布人昵称")
    private String publisherName;

    @Schema(description = "关联的认领申请ID")
    private Long claimId;

    @Schema(description = "归还人用户ID（自行找回时为 null）")
    private Long returnerUserId;

    @Schema(description = "归还人昵称")
    private String returnerName;

    @Schema(description = "确认人用户ID")
    private Long confirmerUserId;

    @Schema(description = "确认人昵称")
    private String confirmerName;

    @Schema(description = "实际归还/找回时间")
    private LocalDateTime returnTime;

    @Schema(description = "确认入库时间")
    private LocalDateTime confirmTime;

    @Schema(description = "归还方式")
    private String method;

    @Schema(description = "备注 / 凭证描述")
    private String remark;

    @Schema(description = "记录创建时间")
    private LocalDateTime createdAt;
}