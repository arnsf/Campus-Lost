package com.itheima.found.controller;

import com.itheima.found.common.Result;
import com.itheima.found.dto.LoginDTO;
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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证", description = "用户登录与当前用户信息")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户登录", description = "用户名 + 密码登录，密码以 BCrypt 校验，成功返回 JWT 令牌与用户信息")
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid LoginDTO dto) {
        return Result.success(authService.login(dto));
    }

    @Operation(summary = "当前登录用户", description = "根据请求头 Authorization: Bearer <token> 解析当前用户")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    public Result<UserVO> me() {
        return Result.success(authService.me());
    }
}
