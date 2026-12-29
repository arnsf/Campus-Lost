package com.itheima.found.service;

import com.itheima.found.dto.LoginDTO;
import com.itheima.found.dto.PasswordUpdateDTO;
import com.itheima.found.dto.ProfileUpdateDTO;
import com.itheima.found.dto.RegisterDTO;
import com.itheima.found.vo.LoginVO;
import com.itheima.found.vo.UserVO;

/**
 * 认证业务：登录、注册、获取当前登录身份，以及个人资料与密码维护。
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

    /**
     * 修改当前登录用户的资料（昵称、头像），返回更新后的用户信息。
     */
    UserVO updateProfile(ProfileUpdateDTO dto);

    /**
     * 修改当前登录用户的密码：先校验原密码，通过后再写入新密码哈希。
     */
    void changePassword(PasswordUpdateDTO dto);
}