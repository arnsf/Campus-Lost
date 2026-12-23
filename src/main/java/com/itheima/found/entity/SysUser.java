package com.itheima.found.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表实体：sys_user
 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    /** BCrypt 哈希，永不存明文 */
    private String password;

    private String nickname;

    /** user 普通用户 / admin 管理员 */
    private String role;

    /** 1 正常 / 0 禁用 */
    private Integer status;

    private String avatar;

    private LocalDateTime createdAt;
}
