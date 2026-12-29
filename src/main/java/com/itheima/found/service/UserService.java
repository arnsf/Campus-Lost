package com.itheima.found.service;

import com.itheima.found.model.Principal;
import com.itheima.found.vo.UserVO;

/**
 * 用户信息业务：按 id 取用户视图，以及身份模型到视图对象的转换。
 */
public interface UserService {

    /**
     * 按 id 查询当前用户信息（普通用户 sys_user 或管理员 sys_admin 皆可）。
     */
    UserVO getVOById(Long id);

    /**
     * 组装用户视图（不含密码）。
     */
    UserVO toVO(Principal principal);
}