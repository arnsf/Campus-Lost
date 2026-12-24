package com.itheima.found.service.impl;

import com.itheima.found.common.ErrorCode;
import com.itheima.found.common.exception.BusinessException;
import com.itheima.found.dto.LoginDTO;
import com.itheima.found.dto.RegisterDTO;
import com.itheima.found.entity.SysUser;
import com.itheima.found.mapper.SysUserMapper;
import com.itheima.found.model.Principal;
import com.itheima.found.service.AuthService;
import com.itheima.found.service.PrincipalService;
import com.itheima.found.service.UserService;
import com.itheima.found.util.JwtUtil;
import com.itheima.found.util.UserContext;
import com.itheima.found.vo.LoginVO;
import com.itheima.found.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final PrincipalService principalService;
    private final UserService userService;
    private final JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public LoginVO login(LoginDTO dto) {
        // 管理员与普通用户分表存储，登录时统一在此处识别，前端无需区分
        Principal principal = principalService.findByUsername(dto.getUsername())
                .orElseThrow(() -> new BusinessException(401, "用户名或密码错误"));
        if (!passwordEncoder.matches(dto.getPassword(), principal.getPassword())) {
            // 统一提示，不暴露"用户不存在"或"密码错误"等内部细节
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (principal.getStatus() != null && principal.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用");
        }
        String token = jwtUtil.generateToken(principal.getId(), principal.getUsername(), principal.getRole());
        return new LoginVO(token, userService.toVO(principal));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginVO register(RegisterDTO dto) {
        String username = dto.getUsername().trim();
        if (principalService.findByUsername(username).isPresent()) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS, "该用户名已被注册");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname().trim() : username);
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        try {
            sysUserMapper.insert(user);
        } catch (DuplicateKeyException e) {
            // 数据库唯一约束兜底：并发注册同名
            throw new BusinessException(ErrorCode.USERNAME_EXISTS, "该用户名已被注册");
        }
        Principal principal = principalService.findById(user.getId()).orElseThrow(
                () -> new BusinessException(500, "注册失败，请稍后重试"));
        String token = jwtUtil.generateToken(principal.getId(), principal.getUsername(), principal.getRole());
        return new LoginVO(token, userService.toVO(principal));
    }

    @Override
    public UserVO me() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录或令牌已失效");
        }
        UserVO vo = userService.getVOById(userId);
        if (vo == null) {
            throw new BusinessException(401, "用户不存在或登录已失效");
        }
        return vo;
    }
}
