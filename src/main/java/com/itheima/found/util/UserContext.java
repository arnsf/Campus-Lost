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

    /** 线程本地存储：每个请求线程各自持有登录信息，请求结束必须清理 */
    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    /** 工具类禁止实例化 */
    private UserContext() {
    }

    /** 写入当前线程的登录信息（由拦截器调用） */
    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    /** 获取当前线程的登录信息，未登录返回 null */
    public static LoginUser get() {
        return HOLDER.get();
    }

    /** 当前登录用户 id，未登录返回 null */
    public static Long getUserId() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getId();
    }

    /** 当前登录用户名，未登录返回 null */
    public static String getUsername() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getUsername();
    }

    /** 当前登录角色（user / admin），未登录返回 null */
    public static String getRole() {
        LoginUser user = HOLDER.get();
        return user == null ? null : user.getRole();
    }

    /** 当前登录身份是否为管理员 */
    public static boolean isAdmin() {
        return "admin".equals(getRole());
    }

    /** 是否已登录（token 有效） */
    public static boolean isAuthenticated() {
        return getUserId() != null;
    }

    /** 清理当前线程的登录信息，防止线程复用导致身份串号 */
    public static void clear() {
        HOLDER.remove();
    }

    /** 登录信息载体：从 JWT 解析出的 id、用户名与角色 */
    @Data
    @AllArgsConstructor
    public static class LoginUser {
        /** 身份 id */
        private Long id;
        /** 登录名 */
        private String username;
        /** 角色：user / admin */
        private String role;
    }
}