package com.itheima.found.service;

import com.itheima.found.entity.SysUser;
import com.itheima.found.vo.UserVO;

public interface UserService {

    UserVO getVOById(Long id);

    UserVO toVO(SysUser user);
}
