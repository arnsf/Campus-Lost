package com.itheima.found.service;

import com.itheima.found.dto.LoginDTO;
import com.itheima.found.dto.RegisterDTO;
import com.itheima.found.vo.LoginVO;
import com.itheima.found.vo.UserVO;

/**
 * 认证业务：登录、注册与获取当前登录身份。
 */
public interface AuthService {

    /**
     * 登录：自动识别普通用户（sys_user）与管理员（sys_admin），返回令牌与用户信息。
     */
    LoginVO login(LoginDTO dto);

    /**
     * 注册普通用户，成功后直接返回令牌（前端可立即进入登录态）。
     */
    LoginVO register(RegisterDTO dto);

    /**
     * 当前登录身份信息。
     */
    UserVO me();
}