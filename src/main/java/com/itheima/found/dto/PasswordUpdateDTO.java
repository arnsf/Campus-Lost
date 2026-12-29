package com.itheima.found.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改密码入参：原密码 + 新密码。
 * <p>
 * 原密码用于校验身份（BCrypt 比对），新密码格式与注册保持一致（6-32 位），
 * 两块明文只在本接口内短暂存在，落库前统一转为 BCrypt 哈希。
 */
@Schema(description = "修改密码入参")
@Data
public class PasswordUpdateDTO {

    @Schema(description = "原密码（明文，后端以 BCrypt 校验）")
    @NotBlank(message = "原密码不能为空")
    private String oldPassword;

    @Schema(description = "新密码：6-32 位", example = "abc123456")
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 32, message = "新密码长度需为 6-32 个字符")
    private String newPassword;
}
