package com.itheima.found.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 提交认领申请入参
 */
@Data
public class ClaimDTO {

    @NotBlank(message = "认领理由不能为空")
    @Size(max = 2000, message = "认领理由长度不能超过2000个字符")
    private String reason;
}
