package com.carpet.service;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.Culture;
import java.util.List;

/**
 * 文化知识服务接口
 */
public interface CultureService {
    /** 获取文化列表（前台） */
    Result<List<Culture>> getCultureList(String category);
    /** 获取文化详情 */
    Result<Culture> getCultureDetail(Long id);
    /** 分页查询 */
    Result<PageResult<Culture>> getCulturePage(String keyword, String category, int pageNum, int pageSize);
    /** 添加 */
    Result<?> addCulture(Culture culture);
    /** 更新 */
    Result<?> updateCulture(Culture culture);
    /** 删除 */
    Result<?> deleteCulture(Long id);
}
