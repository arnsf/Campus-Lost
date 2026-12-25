package com.itheima.found.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.itheima.found.entity.LostItem;
import org.apache.ibatis.annotations.Param;

public interface LostItemMapper extends BaseMapper<LostItem> {

    /**
     * 管理员物品分页：自定义 SQL 绕过 MyBatis-Plus 逻辑删除拦截，
     * 可查询含已删除（deleted=1）的全部物品，便于管理员追溯。
     * deleted 传 null 表示不过滤删除标记（返回全部），0 仅未删，1 仅已删。
     */
    IPage<LostItem> adminSelectPage(Page<LostItem> page,
                                    @Param("type") Integer type,
                                    @Param("status") Integer status,
                                    @Param("deleted") Integer deleted,
                                    @Param("keyword") String keyword);
}
