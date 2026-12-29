package com.itheima.found.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录 / 注册成功后的响应：JWT 令牌 + 用户信息。
 */
@Schema(description = "登录响应：JWT 令牌 + 用户信息")
@Data
@AllArgsConstructor
public class LoginVO {

    @Schema(description = "JWT 令牌，后续请求放到请求头 Authorization: Bearer <token>")
    private String token;

    @Schema(description = "用户信息")
    private UserVO user;
}