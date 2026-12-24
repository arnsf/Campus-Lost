package com.itheima.found.service;

import com.itheima.found.model.Principal;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/**
 * 身份解析服务：屏蔽 sys_user / sys_admin 双表差异，对上层只暴露统一身份。
 */
public interface PrincipalService {

    /**
     * 按登录名查找身份，先查普通用户表，再查管理员表。
     */
    Optional<Principal> findByUsername(String username);

    /**
     * 按 id 查找身份，先查普通用户表，再查管理员表。
     */
    Optional<Principal> findById(Long id);

    /**
     * 批量解析显示名，避免列表接口出现 N+1 查询。
     *
     * @return id -> 显示名（昵称优先）
     */
    Map<Long, String> resolveDisplayNames(Collection<Long> ids);

    /**
     * 解析单个显示名，查不到返回 null。
     */
    String displayName(Long id);
}
