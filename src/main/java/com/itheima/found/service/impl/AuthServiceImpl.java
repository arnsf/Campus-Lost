package com.itheima.found.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.found.common.exception.BusinessException;
import com.itheima.found.dto.LoginDTO;
import com.itheima.found.entity.SysUser;
import com.itheima.found.mapper.SysUserMapper;
import com.itheima.found.service.AuthService;
import com.itheima.found.service.UserService;
import com.itheima.found.util.JwtUtil;
import com.itheima.found.util.UserContext;
import com.itheima.found.vo.LoginVO;
import com.itheima.found.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final UserService userService;
    private final JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            // 统一提示，不暴露"用户不存在"或"密码错误"等内部细节
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(403, "账号已被禁用");
        }
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        return new LoginVO(token, userService.toVO(user));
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
