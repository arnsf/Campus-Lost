package com.itheima.found.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itheima.found.entity.SysAdmin;
import com.itheima.found.entity.SysUser;
import com.itheima.found.mapper.SysAdminMapper;
import com.itheima.found.mapper.SysUserMapper;
import com.itheima.found.model.Principal;
import com.itheima.found.service.PrincipalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 身份查询与维护实现：把 sys_user 与 sys_admin 两张表统一映射为 Principal。
 * <p>
 * 查询时先找普通用户、再找管理员；两张表 id 空间不重叠，因此按 id 查找同样安全。
 * 更新资料 / 密码时同样按 id 先命中普通用户，未命中再落到管理员表。
 */
@Service
@RequiredArgsConstructor
public class PrincipalServiceImpl implements PrincipalService {

    private final SysUserMapper sysUserMapper;
    private final SysAdminMapper sysAdminMapper;

    /** 按登录名查找身份：先普通用户、后管理员 */
    @Override
    public Optional<Principal> findByUsername(String username) {
        if (username == null || username.isBlank()) {
            return Optional.empty();
        }
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (user != null) {
            return Optional.of(toPrincipal(user));
        }
        SysAdmin admin = sysAdminMapper.selectOne(
                new LambdaQueryWrapper<SysAdmin>().eq(SysAdmin::getUsername, username));
        return admin == null ? Optional.empty() : Optional.of(toPrincipal(admin));
    }

    /** 按 id 查找身份：id 不重叠，无需区分表 */
    @Override
    public Optional<Principal> findById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        SysUser user = sysUserMapper.selectById(id);
        if (user != null) {
            return Optional.of(toPrincipal(user));
        }
        SysAdmin admin = sysAdminMapper.selectById(id);
        return admin == null ? Optional.empty() : Optional.of(toPrincipal(admin));
    }

    /** 批量解析展示名：一次查询涉及的所有用户，返回 id → 昵称 的映射 */
    @Override
    public Map<Long, String> resolveDisplayNames(Collection<Long> ids) {
        Map<Long, String> result = new HashMap<>();
        if (ids == null || ids.isEmpty()) {
            return result;
        }
        // 两张表的 id 空间不重叠，各查一次即可，不存在同一 id 命中两表的情况
        sysUserMapper.selectBatchIds(ids).forEach(u ->
                result.put(u.getId(), displayName(u.getNickname(), u.getUsername())));
        sysAdminMapper.selectBatchIds(ids).forEach(a ->
                result.put(a.getId(), displayName(a.getNickname(), a.getUsername())));
        return result;
    }

    /** 单个用户的展示名，查不到时返回 null */
    @Override
    public String displayName(Long id) {
        return findById(id).map(Principal::displayName).orElse(null);
    }

    /** 更新资料：普通用户可改昵称与头像；管理员表无头像字段，只更新昵称 */
    @Override
    public Optional<Principal> updateProfile(Long id, String nickname, String avatar) {
        SysUser user = id == null ? null : sysUserMapper.selectById(id);
        if (user != null) {
            // 两项都不修改时无需执行更新，直接回显当前身份
            if (nickname != null || avatar != null) {
                sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, id)
                        .set(nickname != null, SysUser::getNickname, nickname)
                        .set(avatar != null, SysUser::getAvatar, avatar));
            }
            return Optional.of(toPrincipal(sysUserMapper.selectById(id)));
        }
        SysAdmin admin = id == null ? null : sysAdminMapper.selectById(id);
        if (admin != null) {
            if (nickname != null) {
                sysAdminMapper.update(null, new LambdaUpdateWrapper<SysAdmin>()
                        .eq(SysAdmin::getId, id)
                        .set(SysAdmin::getNickname, nickname));
                return Optional.of(toPrincipal(sysAdminMapper.selectById(id)));
            }
            return Optional.of(toPrincipal(admin));
        }
        return Optional.empty();
    }

    /** 更新密码：先按普通用户更新，未命中再按管理员更新 */
    @Override
    public boolean updatePassword(Long id, String password) {
        if (id == null) {
            return false;
        }
        if (sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                .eq(SysUser::getId, id)
                .set(SysUser::getPassword, password)) > 0) {
            return true;
        }
        return sysAdminMapper.update(null, new LambdaUpdateWrapper<SysAdmin>()
                .eq(SysAdmin::getId, id)
                .set(SysAdmin::getPassword, password)) > 0;
    }

    /** 普通用户实体转身份模型，角色固定为 USER */
    private Principal toPrincipal(SysUser user) {
        return new Principal(user.getId(), user.getUsername(), user.getPassword(),
                user.getNickname(), user.getAvatar(), user.getStatus(), Principal.ROLE_USER);
    }

    /** 管理员实体转身份模型，角色固定为 ADMIN */
    private Principal toPrincipal(SysAdmin admin) {
        return new Principal(admin.getId(), admin.getUsername(), admin.getPassword(),
                admin.getNickname(), null, admin.getStatus(), Principal.ROLE_ADMIN);
    }

    /** 展示名优先取昵称，昵称为空时回退为登录名 */
    private String displayName(String nickname, String username) {
        return nickname != null && !nickname.isBlank() ? nickname : username;
    }
}