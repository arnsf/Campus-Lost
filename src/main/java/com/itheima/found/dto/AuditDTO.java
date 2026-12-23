package com.itheima.found.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 审核认领申请入参
 */
@Data
public class AuditDTO {

    /** 审核结果：1 通过 / 2 拒绝 */
    @NotNull(message = "审核结果不能为空")
    @Min(value = 1, message = "审核结果不正确")
    @Max(value = 2, message = "审核结果不正确")
    private Integer status;

    /** 拒绝原因（拒绝时可选，未填默认「审核未通过」） */
    @Size(max = 255, message = "拒绝原因长度不能超过255个字符")
    private String rejectReason;
}
