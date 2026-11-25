package com.carpet.service;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.Category;
import java.util.List;

/**
 * 分类服务接口
 */
public interface CategoryService {
    /** 获取所有分类 */
    Result<List<Category>> getAllCategories();
    /** 分页查询分类 */
    Result<PageResult<Category>> getCategoryPage(String keyword, int pageNum, int pageSize);
    /** 添加分类 */
    Result<?> addCategory(Category category);
    /** 更新分类 */
    Result<?> updateCategory(Category category);
    /** 删除分类 */
    Result<?> deleteCategory(Long id);
}
