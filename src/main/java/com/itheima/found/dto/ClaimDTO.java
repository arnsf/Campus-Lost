package com.itheima.found.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 提交认领申请入参：认领理由（用于证明物品归属的特征凭证描述）。
 */
@Schema(description = "提交认领申请入参")
@Data
public class ClaimDTO {

    @Schema(description = "认领理由（物品特征凭证描述）", example = "包内有一张校园卡和一支蓝色钢笔")
    @NotBlank(message = "认领理由不能为空")
    @Size(max = 2000, message = "认领理由长度不能超过2000个字符")
    private String reason;
}