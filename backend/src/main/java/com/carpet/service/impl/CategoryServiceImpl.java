package com.carpet.service.impl;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.Category;
import com.carpet.mapper.CategoryMapper;
import com.carpet.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 分类服务实现类
 */
@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public Result<List<Category>> getAllCategories() {
        return Result.success(categoryMapper.findAll());
    }

    @Override
    public Result<PageResult<Category>> getCategoryPage(String keyword, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Category> list = categoryMapper.findPage(keyword, offset, pageSize);
        long total = categoryMapper.countTotal(keyword);
        return Result.success(new PageResult<>(total, list, pageNum, pageSize));
    }

    @Override
    public Result<?> addCategory(Category category) {
        if (category.getStatus() == null) category.setStatus(1);
        if (category.getSort() == null) category.setSort(0);
        categoryMapper.insert(category);
        return Result.success("分类添加成功");
    }

    @Override
    public Result<?> updateCategory(Category category) {
        categoryMapper.update(category);
        return Result.success("分类更新成功");
    }

    @Override
    public Result<?> deleteCategory(Long id) {
        categoryMapper.deleteById(id);
        return Result.success("分类删除成功");
    }
}
