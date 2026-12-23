package com.itheima.found.service;

import com.itheima.found.dto.CategoryDTO;
import com.itheima.found.entity.Category;

import java.util.List;

public interface CategoryService {

    /** 启用中的分类（公开） */
    List<Category> listEnabled();

    /** 全部分类（管理员） */
    List<Category> listAll();

    Category create(CategoryDTO dto);

    Category update(Long id, CategoryDTO dto);

    void delete(Long id);
}
