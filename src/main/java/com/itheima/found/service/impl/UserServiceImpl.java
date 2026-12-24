package com.itheima.found.service.impl;

import com.itheima.found.model.Principal;
import com.itheima.found.service.PrincipalService;
import com.itheima.found.service.UserService;
import com.itheima.found.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final PrincipalService principalService;

    @Override
    public UserVO getVOById(Long id) {
        return principalService.findById(id).map(this::toVO).orElse(null);
    }

    @Override
    public UserVO toVO(Principal principal) {
        if (principal == null) {
            return null;
        }
        UserVO vo = new UserVO();
        vo.setId(principal.getId());
        vo.setUsername(principal.getUsername());
        vo.setNickname(principal.getNickname());
        vo.setRole(principal.getRole());
        vo.setAvatar(principal.getAvatar());
        return vo;
    }
}
