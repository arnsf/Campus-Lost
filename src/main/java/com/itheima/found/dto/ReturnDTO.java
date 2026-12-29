package com.itheima.found.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 确认归还入参：claimId 有值表示基于已通过的认领申请归还，
 * 为空表示发布者自行找回；归还时间、方式、备注均为选填。
 */
@Schema(description = "确认归还入参")
@Data
public class ReturnDTO {

    @Schema(description = "关联的认领申请ID（有认领审核通过时传；发布者自行找回不传）")
    private Long claimId;

    @Schema(description = "实际归还/找回时间（选填）")
    private LocalDateTime returnTime;

    @Schema(description = "归还方式：线下交付 / 邮寄 / 其他（选填）")
    @Size(max = 50, message = "归还方式长度不能超过50个字符")
    private String method;

    @Schema(description = "备注 / 凭证描述（选填，建议自行找回时填写说明）")
    @Size(max = 500, message = "备注长度不能超过500个字符")
    private String remark;
}