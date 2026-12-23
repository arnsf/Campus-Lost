package com.itheima.found.service.impl;

import com.itheima.found.entity.SysUser;
import com.itheima.found.mapper.SysUserMapper;
import com.itheima.found.service.UserService;
import com.itheima.found.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final SysUserMapper sysUserMapper;

    @Override
    public UserVO getVOById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        return user == null ? null : toVO(user);
    }

    @Override
    public UserVO toVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole());
        vo.setAvatar(user.getAvatar());
        return vo;
    }
}
