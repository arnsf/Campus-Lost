package com.itheima.found.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户表实体：sys_user。
 * <p>
 * 只保存普通用户；管理员存放在 sys_admin 表，两张表 id 空间不重叠。
 */
@Data
@TableName("sys_user")
public class SysUser {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 登录名（唯一） */
    private String username;

    /** BCrypt 哈希，永不存明文 */
    private String password;

    /** 昵称，注册时未填则默认与登录名相同 */
    private String nickname;

    /** 1 正常 / 0 禁用 */
    private Integer status;

    /** 头像路径 */
    private String avatar;

    /** 注册时间 */
    private LocalDateTime createdAt;
}