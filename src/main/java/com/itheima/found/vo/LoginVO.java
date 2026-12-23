package com.itheima.found.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录响应：JWT 令牌 + 用户信息
 */
@Data
@AllArgsConstructor
public class LoginVO {

    private String token;
    private UserVO user;
}
