package com.itheima.found.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 注册入参：注册普通用户，用户名与密码格式在参数校验阶段即拦截，
 * 昵称可选，不填时默认使用登录名。
 */
@Schema(description = "注册入参")
@Data
public class RegisterDTO {

    @Schema(description = "登录名：4-20 位字母、数字或下划线", example = "zhangsan")
    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 20, message = "用户名长度需为 4-20 个字符")
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "用户名只能包含字母、数字或下划线")
    private String username;

    @Schema(description = "密码：6-32 位", example = "abc123456")
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度需为 6-32 个字符")
    private String password;

    @Schema(description = "昵称，可选；不填则默认与登录名相同", example = "张三")
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;
}