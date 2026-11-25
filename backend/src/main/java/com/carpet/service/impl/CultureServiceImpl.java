package com.carpet.service.impl;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.Culture;
import com.carpet.mapper.CultureMapper;
import com.carpet.service.CultureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文化知识服务实现类
 */
@Service
public class CultureServiceImpl implements CultureService {

    @Autowired
    private CultureMapper cultureMapper;

    @Override
    public Result<List<Culture>> getCultureList(String category) {
        return Result.success(cultureMapper.findAll(category));
    }

    @Override
    public Result<Culture> getCultureDetail(Long id) {
        Culture culture = cultureMapper.findById(id);
        if (culture == null) return Result.error("文章不存在");
        return Result.success(culture);
    }

    @Override
    public Result<PageResult<Culture>> getCulturePage(String keyword, String category, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Culture> list = cultureMapper.findPage(keyword, category, offset, pageSize);
        long total = cultureMapper.countTotal(keyword, category);
        return Result.success(new PageResult<>(total, list, pageNum, pageSize));
    }

    @Override
    public Result<?> addCulture(Culture culture) {
        if (culture.getStatus() == null) culture.setStatus(1);
        cultureMapper.insert(culture);
        return Result.success("文化文章添加成功");
    }

    @Override
    public Result<?> updateCulture(Culture culture) {
        cultureMapper.update(culture);
        return Result.success("文化文章更新成功");
    }

    @Override
    public Result<?> deleteCulture(Long id) {
        cultureMapper.deleteById(id);
        return Result.success("文化文章删除成功");
    }
}
