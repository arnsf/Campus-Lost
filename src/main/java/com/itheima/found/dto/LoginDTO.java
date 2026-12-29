package com.itheima.found.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录入参：用户名 + 明文密码（后端使用 BCrypt 校验，不存储明文）。
 */
@Schema(description = "登录入参")
@Data
public class LoginDTO {

    @Schema(description = "用户名", example = "zhangsan")
    @NotBlank(message = "用户名不能为空")
    private String username;

    @Schema(description = "密码（明文，后端以 BCrypt 校验）")
    @NotBlank(message = "密码不能为空")
    private String password;
}