package com.itheima.found.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一身份模型：把 sys_user（普通用户）与 sys_admin（管理员）两张表抽象成同一种身份。
 * <p>
 * 两张表的 id 空间不重叠（管理员从 100001 起），因此仅凭 id 即可无歧义地定位身份，
 * 业务表里的 user_id / audit_user_id 无需改造。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Principal {

    /** user 普通用户 / admin 管理员 */
    public static final String ROLE_USER = "user";
    public static final String ROLE_ADMIN = "admin";

    /** 身份 id（两张表内均唯一） */
    private Long id;

    /** 登录名 */
    private String username;

    /** BCrypt 哈希，仅用于登录比对，不对外输出 */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 头像路径，管理员无头像 */
    private String avatar;

    /** 1 正常 / 0 禁用 */
    private Integer status;

    /** user / admin */
    private String role;

    /** 是否管理员 */
    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    /** 显示名：优先昵称，缺省用登录名 */
    public String displayName() {
        return nickname != null && !nickname.isBlank() ? nickname : username;
    }
}