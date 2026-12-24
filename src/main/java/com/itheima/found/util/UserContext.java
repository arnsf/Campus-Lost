package com.itheima.found.util;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 当前登录身份上下文（ThreadLocal），由 JwtInterceptor 写入、请求结束清理。
 * <p>
 * 登录主体可能是普通用户（sys_user）也可能是管理员（sys_admin），
 * 两张表 id 空间不重叠，因此 id 唯一确定身份，role 用于区分权限。
 */
public class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getId();
    }

    public static String getUsername() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getUsername();
    }

    public static String getRole() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getRole();
    }

    public static boolean isAdmin() {
        return "admin".equals(getRole());
    }

    /** 是否已登录（token 有效） */
    public static boolean isAuthenticated() {
        return getUserId() != null;
    }

    public static void clear() {
        HOLDER.remove();
    }

    @Data
    @AllArgsConstructor
    public static class LoginUser {
        private Long id;
        private String username;
        private String role;
    }
}
