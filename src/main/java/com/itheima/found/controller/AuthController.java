package com.itheima.found.controller;

import com.itheima.found.annotation.PublicApi;
import com.itheima.found.common.Result;
import com.itheima.found.dto.LoginDTO;
import com.itheima.found.dto.PasswordUpdateDTO;
import com.itheima.found.dto.ProfileUpdateDTO;
import com.itheima.found.dto.RegisterDTO;
import com.itheima.found.service.AuthService;
import com.itheima.found.vo.LoginVO;
import com.itheima.found.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：注册、登录、获取当前登录用户信息，以及修改资料与修改密码。
 * <p>
 * 登录 / 注册为公开接口（标注 {@link PublicApi}），其余接口需在请求头携带
 * Authorization: Bearer &lt;token&gt;。
 */
@Tag(name = "认证", description = "用户注册、登录与当前用户信息")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户登录",
            description = "用户名 + 密码登录，密码以 BCrypt 校验。普通用户与管理员使用同一入口，"
                    + "后端会自动在 sys_user / sys_admin 中识别身份，成功后返回 JWT 令牌与用户信息"
                    + "（user.role 为 user 或 admin，前端据此控制菜单与按钮显隐）。")
    @PublicApi
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    @Operation(summary = "注册普通用户",
            description = "用户名 4-20 位字母/数字/下划线，密码 6-32 位。注册成功直接返回令牌，前端可立即进入登录态。"
                    + "用户名重复返回错误码 1001。")
    @PublicApi
    @PostMapping("/register")
    public Result<LoginVO> register(@RequestBody @Valid RegisterDTO dto) {
        return Result.success(authService.register(dto));
    }

    @Operation(summary = "当前登录用户", description = "根据请求头 Authorization: Bearer <token> 解析当前用户")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.success(authService.me());
    }

    @Operation(summary = "修改个人资料",
            description = "修改当前登录用户的昵称与头像，仅对本人生效。昵称、头像为 null 或空串表示该项不修改；"
                    + "头像先调 /api/upload 拿到 path 再传入（传完整 url 也可，后端自动截取相对路径）。"
                    + "登录名作为登录凭据不允许修改；管理员账号只有昵称生效（sys_admin 表无头像字段）。")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@RequestBody @Valid ProfileUpdateDTO dto) {
        return Result.success(authService.updateProfile(dto));
    }

    @Operation(summary = "修改密码",
            description = "校验原密码通过后写入新密码（BCrypt 哈希，永不存明文）。原密码错误或新旧密码相同均返回 400 + 提示语；"
                    + "修改成功后当前令牌仍然有效，前端按需提示重新登录即可。")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody @Valid PasswordUpdateDTO dto) {
        authService.changePassword(dto);
        return Result.success();
    }
}