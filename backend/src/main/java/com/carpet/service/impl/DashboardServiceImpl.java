package com.carpet.service.impl;

import com.carpet.common.Result;
import com.carpet.mapper.*;
import com.carpet.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据看板服务实现类
 * 提供后台首页统计图表数据
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    public Result<Map<String, Object>> getDashboardData() {
        return getDashboardData(null);
    }

    @Override
    public Result<Map<String, Object>> getDashboardData(Long merchantId) {
        Map<String, Object> data = new HashMap<>();

        // 1. 最近30天销售额趋势
        List<Map<String, Object>> salesTrend = orderMapper.countRecentSales(30, merchantId);
        data.put("salesTrend", salesTrend);

        // 2. 订单状态分布
        List<Map<String, Object>> orderStatus = orderMapper.countByStatus(merchantId);
        data.put("orderStatus", orderStatus);

        // 3. 商品分类销量
        List<Map<String, Object>> categorySales = productMapper.countSalesByCategory(merchantId);
        data.put("categorySales", categorySales);

        // 4. 用户注册趋势（最近30天）—— 商家视角下不区分，仍展示全平台增长
        List<Map<String, Object>> userTrend = userMapper.countRecentUsers(30);
        data.put("userTrend", userTrend);

        // 5. 热销商品TOP10
        List<Map<String, Object>> topProducts = productMapper.findTopSales(10, merchantId);
        data.put("topProducts", topProducts);

        // 6. 各产地销售额
        List<Map<String, Object>> originSales = productMapper.countSalesByOrigin(merchantId);
        data.put("originSales", originSales);

        // 7. 评价评分分布（暂保留全平台维度）
        List<Map<String, Object>> ratingDist = reviewMapper.countByRating();
        data.put("ratingDistribution", ratingDist);

        // 8. 各商家平均评分
        List<Map<String, Object>> merchantRating = reviewMapper.avgRatingByMerchant();
        if (merchantId != null && merchantRating != null) {
            // 商家只看自己
            List<Map<String, Object>> filtered = new java.util.ArrayList<>();
            for (Map<String, Object> m : merchantRating) {
                Object mid = m.get("merchantId");
                if (mid != null && merchantId.equals(((Number) mid).longValue())) {
                    filtered.add(m);
                }
            }
            merchantRating = filtered;
        }
        data.put("merchantRating", merchantRating);

        // 汇总数据
        Map<String, Object> summary = orderMapper.totalSales(merchantId);
        long totalUsers;
        if (merchantId != null) {
            // 商家视角：自有商品总数 & 自有订单总用户数
            totalUsers = userMapper.countMerchantBuyers(merchantId);
        } else {
            totalUsers = userMapper.countTotal(null, null);
        }
        long totalProducts = productMapper.countTotal(null, null, merchantId, null);
        summary.put("totalUsers", totalUsers);
        summary.put("totalProducts", totalProducts);
        data.put("summary", summary);

        return Result.success(data);
    }
}
