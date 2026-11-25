package com.carpet.controller;

import com.carpet.common.Result;
import com.carpet.entity.Culture;
import com.carpet.service.CultureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 文化知识控制器
 */
@RestController
@RequestMapping("/api/culture")
public class CultureController {

    @Autowired
    private CultureService cultureService;

    /** 文化列表（支持分页和关键词搜索） */
    @GetMapping("/list")
    public Result<?> getCultureList(@RequestParam(defaultValue = "") String keyword,
                                    @RequestParam(defaultValue = "1") int pageNum,
                                    @RequestParam(defaultValue = "10") int pageSize) {
        return cultureService.getCulturePage(keyword, "", pageNum, pageSize);
    }

    /** 文化详情 */
    @GetMapping("/{id}")
    public Result<?> getCultureDetail(@PathVariable Long id) {
        return cultureService.getCultureDetail(id);
    }

    /** 添加文化资讯 */
    @PostMapping("/add")
    public Result<?> addCulture(@RequestBody Culture culture) {
        return cultureService.addCulture(culture);
    }

    /** 更新文化资讯 */
    @PutMapping("/update")
    public Result<?> updateCulture(@RequestBody Culture culture) {
        return cultureService.updateCulture(culture);
    }

    /** 删除文化资讯 */
    @DeleteMapping("/{id}")
    public Result<?> deleteCulture(@PathVariable Long id) {
        return cultureService.deleteCulture(id);
    }
}
