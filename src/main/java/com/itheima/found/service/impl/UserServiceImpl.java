package com.itheima.found.service.impl;

import com.itheima.found.model.Principal;
import com.itheima.found.service.PrincipalService;
import com.itheima.found.service.UserService;
import com.itheima.found.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 用户信息业务实现：身份模型 Principal 与视图对象 UserVO 之间的转换。
 * <p>
 * 昵称缺失时回退为登录名，保证前端展示不出现空白。
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final PrincipalService principalService;

    /** 按 id 查询用户信息，不存在时返回 null */
    @Override
    public UserVO getVOById(Long id) {
        return principalService.findById(id).map(this::toVO).orElse(null);
    }

    /** 把身份模型转换为视图对象，供接口返回 */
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