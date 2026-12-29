package com.itheima.found.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 修改个人资料入参：只开放昵称与头像两项。
 * <p>
 * 登录名是登录凭据，一经注册不可修改；昵称、头像为 null 或空串时表示该项不修改，
 * 头像通过先调上传接口拿到相对路径再传入。
 */
@Schema(description = "修改个人资料入参")
@Data
public class ProfileUpdateDTO {

    @Schema(description = "昵称，null 或空串表示不修改", example = "张三")
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    @Schema(description = "头像路径（先调 /api/upload 获取，取返回的 path），null 或空串表示不修改",
            example = "/upload/2026/12/6f1c2d9e0a4b4c8f9d3e2a1b0c9d8e7f.png")
    @Size(max = 255, message = "头像路径过长")
    private String avatar;
}
