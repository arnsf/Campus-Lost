package com.itheima.found.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户信息视图：对外输出的用户字段，刻意不含密码。
 */
@Schema(description = "用户信息（不含密码）")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserVO {

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "登录名")
    private String username;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "角色：user 普通用户 / admin 管理员")
    private String role;

    @Schema(description = "头像路径")
    private String avatar;
}