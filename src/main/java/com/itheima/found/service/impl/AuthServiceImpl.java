package com.itheima.found.service.impl;

import com.itheima.found.common.ErrorCode;
import com.itheima.found.common.exception.BusinessException;
import com.itheima.found.dto.LoginDTO;
import com.itheima.found.dto.PasswordUpdateDTO;
import com.itheima.found.dto.ProfileUpdateDTO;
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

/**
 * 认证业务实现：登录、注册、当前用户信息与个人资料维护。
 * <p>
 * 普通用户与管理员分表存储，统一经 PrincipalService 抽象成同一种身份，
 * 登录时自动识别，前端无需区分登录入口。
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final PrincipalService principalService;
    private final UserService userService;
    private final JwtUtil jwtUtil;

    /** 密码加密器：只存 BCrypt 哈希，登录时比对哈希 */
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
        // 先按登录名查重（普通用户与管理员共用同一命名空间）
        String username = dto.getUsername().trim();
        if (principalService.findByUsername(username).isPresent()) {
            throw new BusinessException(ErrorCode.USERNAME_EXISTS, "该用户名已被注册");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        // 昵称未填时默认与登录名一致
        user.setNickname(StringUtils.hasText(dto.getNickname()) ? dto.getNickname().trim() : username);
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        try {
            sysUserMapper.insert(user);
        } catch (DuplicateKeyException e) {
            // 数据库唯一约束兜底：并发注册同名
            throw new BusinessException(ErrorCode.USERNAME_EXISTS, "该用户名已被注册");
        }
        // 注册成功后重新解析身份并直接签发令牌，前端可立即进入登录态
        Principal principal = principalService.findById(user.getId()).orElseThrow(
                () -> new BusinessException(500, "注册失败，请稍后重试"));
        String token = jwtUtil.generateToken(principal.getId(), principal.getUsername(), principal.getRole());
        return new LoginVO(token, userService.toVO(principal));
    }

    @Override
    public UserVO me() {
        Long userId = requireLoginId();
        UserVO vo = userService.getVOById(userId);
        if (vo == null) {
            throw new BusinessException(401, "用户不存在或登录已失效");
        }
        return vo;
    }

    /** 修改资料：只能改自己的昵称与头像，登录名作为登录凭据不允许修改 */
    @Override
    public UserVO updateProfile(ProfileUpdateDTO dto) {
        Long userId = requireLoginId();
        // 昵称、头像为空表示该项不修改，避免覆盖已有资料
        String nickname = StringUtils.hasText(dto.getNickname()) ? dto.getNickname().trim() : null;
        String avatar = StringUtils.hasText(dto.getAvatar()) ? normalizeAvatar(dto.getAvatar()) : null;
        if (nickname == null && avatar == null) {
            throw new BusinessException(400, "请至少填写一项要修改的资料");
        }
        return principalService.updateProfile(userId, nickname, avatar)
                .map(userService::toVO)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
    }

    /** 修改密码：先校验原密码，通过后再写入新密码的 BCrypt 哈希 */
    @Override
    public void changePassword(PasswordUpdateDTO dto) {
        Long userId = requireLoginId();
        Principal principal = principalService.findById(userId)
                .orElseThrow(() -> new BusinessException(404, "用户不存在"));
        if (!passwordEncoder.matches(dto.getOldPassword(), principal.getPassword())) {
            // 原密码不符时直接拒绝，提示语不暴露内部细节
            throw new BusinessException(400, "原密码不正确");
        }
        if (passwordEncoder.matches(dto.getNewPassword(), principal.getPassword())) {
            throw new BusinessException(400, "新密码不能与原密码相同");
        }
        if (!principalService.updatePassword(userId, passwordEncoder.encode(dto.getNewPassword()))) {
            throw new BusinessException(500, "密码修改失败，请稍后重试");
        }
    }

    /** 取当前登录用户 id，未登录直接抛出 401 */
    private Long requireLoginId() {
        // 身份由 JwtInterceptor 解析并写入 UserContext，这里直接取用
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "未登录或令牌已失效");
        }
        return userId;
    }

    /**
     * 归一化头像路径：前端可能传上传接口返回的完整地址，这里统一截取
     * /upload/ 开头的相对路径落库，避免把域名写死在数据库里。
     */
    private String normalizeAvatar(String raw) {
        String path = raw.trim();
        int idx = path.indexOf("/upload/");
        if (idx >= 0) {
            path = path.substring(idx);
        }
        if (!path.startsWith("/upload/") || path.contains("..") || path.length() > 255) {
            throw new BusinessException(400, "头像路径不合法");
        }
        return path;
    }
}