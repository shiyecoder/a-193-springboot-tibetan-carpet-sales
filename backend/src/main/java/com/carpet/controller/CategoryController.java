package com.carpet.controller;

import com.carpet.common.Result;
import com.carpet.entity.Category;
import com.carpet.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 分类控制器
 */
@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /** 获取所有分类 */
    @GetMapping("/list")
    public Result<?> getAllCategories() {
        return categoryService.getAllCategories();
    }

    /** 添加分类 */
    @PostMapping("/add")
    public Result<?> addCategory(@RequestBody Category category) {
        return categoryService.addCategory(category);
    }

    /** 更新分类 */
    @PutMapping("/update")
    public Result<?> updateCategory(@RequestBody Category category) {
        return categoryService.updateCategory(category);
    }

    /** 删除分类 */
    @DeleteMapping("/{id}")
    public Result<?> deleteCategory(@PathVariable Long id) {
        return categoryService.deleteCategory(id);
    }
}
