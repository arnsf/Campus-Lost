package com.itheima.found.service;

import com.itheima.found.dto.CategoryDTO;
import com.itheima.found.entity.Category;

import java.util.List;

/**
 * 分类业务：公开的启用分类查询，以及管理员维护分类。
 */
public interface CategoryService {

    /** 启用中的分类（公开） */
    List<Category> listEnabled();

    /** 全部分类（管理员） */
    List<Category> listAll();

    /** 新增分类：名称唯一，sort 默认 0，status 默认 1 */
    Category create(CategoryDTO dto);

    /** 修改分类：sort / status 传 null 时保持原值 */
    Category update(Long id, CategoryDTO dto);

    /** 删除分类：分类下存在未删除的物品信息时拒绝删除 */
    void delete(Long id);
}