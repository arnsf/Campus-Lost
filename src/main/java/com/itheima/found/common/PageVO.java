package com.itheima.found.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 分页返回结构：{records, total, current, size}。
 * <p>
 * 与 MyBatis-Plus 的 IPage 字段一一对应，通过 {@link #of} 方法转换，
 * 避免把框架的分页对象直接暴露给前端。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageVO<T> {

    /** 当前页数据 */
    private List<T> records;
    /** 总记录数 */
    private long total;
    /** 当前页码（从 1 开始） */
    private long current;
    /** 每页条数 */
    private long size;

    /** 由 MyBatis-Plus 分页对象转换为前端分页结构 */
    public static <T> PageVO<T> of(IPage<T> page) {
        return new PageVO<>(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }
}