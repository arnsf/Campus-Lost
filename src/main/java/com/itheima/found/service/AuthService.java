package com.itheima.found.service;

import com.itheima.found.dto.LoginDTO;
import com.itheima.found.vo.LoginVO;
import com.itheima.found.vo.UserVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    UserVO me();
}
