package com.carpet.service;

import com.carpet.common.Result;
import java.util.Map;

/**
 * 数据看板服务接口
 */
public interface DashboardService {
    /** 获取所有统计数据（管理员视角） */
    Result<Map<String, Object>> getDashboardData();
    /** 获取所有统计数据（按商家筛选；merchantId 为 null 时与上同） */
    Result<Map<String, Object>> getDashboardData(Long merchantId);
}
