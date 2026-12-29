package com.itheima.found.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 管理员表实体：sys_admin。
 * <p>
 * 与普通用户表 sys_user 分开存储，管理员 id 从 100001 起（高位段），
 * 与 sys_user 的 id 空间不重叠，因此业务表里的 user_id / audit_user_id
 * 存数字 id 即可，无需额外区分身份类型的字段。
 */
@Schema(description = "管理员")
@Data
@TableName("sys_admin")
public class SysAdmin {

    @Schema(description = "管理员ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "登录名")
    private String username;

    /** BCrypt 哈希，永不存明文 */
    private String password;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "状态：1 正常 / 0 禁用")
    private Integer status;

    /** 创建时间 */
    private LocalDateTime createdAt;
}