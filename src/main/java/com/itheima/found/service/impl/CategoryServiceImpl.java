package com.itheima.found.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.found.common.exception.BusinessException;
import com.itheima.found.dto.CategoryDTO;
import com.itheima.found.entity.Category;
import com.itheima.found.entity.LostItem;
import com.itheima.found.mapper.CategoryMapper;
import com.itheima.found.mapper.LostItemMapper;
import com.itheima.found.service.CategoryService;
import com.itheima.found.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;
    private final LostItemMapper lostItemMapper;

    @Override
    public List<Category> listEnabled() {
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort)
                .orderByAsc(Category::getId));
    }

    @Override
    public List<Category> listAll() {
        requireAdmin();
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                .orderByAsc(Category::getSort)
                .orderByAsc(Category::getId));
    }

    @Override
    public Category create(CategoryDTO dto) {
        requireAdmin();
        String name = dto.getName().trim();
        checkNameUnique(name, null);
        Category category = new Category();
        category.setName(name);
        category.setSort(dto.getSort() == null ? 0 : dto.getSort());
        category.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
        categoryMapper.insert(category);
        return category;
    }

    @Override
    public Category update(Long id, CategoryDTO dto) {
        requireAdmin();
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        String name = dto.getName().trim();
        checkNameUnique(name, id);
        category.setName(name);
        if (dto.getSort() != null) {
            category.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            category.setStatus(dto.getStatus());
        }
        categoryMapper.updateById(category);
        return category;
    }

    @Override
    public void delete(Long id) {
        requireAdmin();
        Category category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(404, "分类不存在");
        }
        Long usedCount = lostItemMapper.selectCount(
                new LambdaQueryWrapper<LostItem>().eq(LostItem::getCategoryId, id));
        if (usedCount != null && usedCount > 0) {
            throw new BusinessException(400, "该分类下存在物品信息，无法删除");
        }
        categoryMapper.deleteById(id);
    }

    private void requireAdmin() {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "无权限操作");
        }
    }

    private void checkNameUnique(String name, Long excludeId) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<Category>()
                .eq(Category::getName, name);
        if (excludeId != null) {
            wrapper.ne(Category::getId, excludeId);
        }
        Long count = categoryMapper.selectCount(wrapper);
        if (count != null && count > 0) {
            throw new BusinessException(400, "分类名称已存在");
        }
    }
}
