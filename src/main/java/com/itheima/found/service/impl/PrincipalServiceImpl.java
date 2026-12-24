package com.itheima.found.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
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

@Service
@RequiredArgsConstructor
public class PrincipalServiceImpl implements PrincipalService {

    private final SysUserMapper sysUserMapper;
    private final SysAdminMapper sysAdminMapper;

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

    @Override
    public String displayName(Long id) {
        return findById(id).map(Principal::displayName).orElse(null);
    }

    private Principal toPrincipal(SysUser user) {
        return new Principal(user.getId(), user.getUsername(), user.getPassword(),
                user.getNickname(), user.getAvatar(), user.getStatus(), Principal.ROLE_USER);
    }

    private Principal toPrincipal(SysAdmin admin) {
        return new Principal(admin.getId(), admin.getUsername(), admin.getPassword(),
                admin.getNickname(), null, admin.getStatus(), Principal.ROLE_ADMIN);
    }

    private String displayName(String nickname, String username) {
        return nickname != null && !nickname.isBlank() ? nickname : username;
    }
}
