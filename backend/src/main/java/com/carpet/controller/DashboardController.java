package com.carpet.controller;

import com.carpet.common.Result;
import com.carpet.entity.User;
import com.carpet.mapper.UserMapper;
import com.carpet.service.DashboardService;
import com.carpet.service.impl.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 数据看板控制器 - 提供前端Dashboard所需的各项图表数据
 * 自动根据登录用户角色：管理员看全平台数据，商家仅看自己范围内的数据。
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;
    @Autowired
    private UserMapper userMapper;

    /** 解析当前用户对应的 merchantId（仅商家角色返回非空） */
    private Long resolveMerchantId(String token) {
        if (token == null || token.isEmpty()) return null;
        Long uid = UserServiceImpl.getUserIdByToken(token);
        if (uid == null) return null;
        User u = userMapper.findById(uid);
        if (u == null) return null;
        return Integer.valueOf(1).equals(u.getRole()) ? uid : null;
    }

    /** 获取所有统计数据 */
    @GetMapping("/data")
    public Result<?> getDashboardData(@RequestHeader(value = "Authorization", required = false) String token) {
        return dashboardService.getDashboardData(resolveMerchantId(token));
    }

    /** 统计卡片数据 */
    @GetMapping("/stats")
    public Result<?> getStats(@RequestHeader(value = "Authorization", required = false) String token) {
        Result<Map<String, Object>> r = dashboardService.getDashboardData(resolveMerchantId(token));
        Map<String, Object> all = r.getData();
        @SuppressWarnings("unchecked")
        Map<String, Object> summary = (Map<String, Object>) all.get("summary");
        Map<String, Object> stats = new HashMap<>();
        stats.put("productCount", summary.getOrDefault("totalProducts", 0));
        stats.put("userCount", summary.getOrDefault("totalUsers", 0));
        stats.put("orderCount", summary.getOrDefault("totalOrders", 0));
        stats.put("totalSales", summary.getOrDefault("totalAmount", 0));
        return Result.success(stats);
    }

    @GetMapping("/salesTrend")
    public Result<?> getSalesTrend(@RequestHeader(value = "Authorization", required = false) String token) {
        return extractField("salesTrend", token);
    }

    @GetMapping("/orderStatus")
    public Result<?> getOrderStatus(@RequestHeader(value = "Authorization", required = false) String token) {
        return extractField("orderStatus", token);
    }

    @GetMapping("/categorySales")
    public Result<?> getCategorySales(@RequestHeader(value = "Authorization", required = false) String token) {
        return extractField("categorySales", token);
    }

    @GetMapping("/topSales")
    public Result<?> getTopSales(@RequestHeader(value = "Authorization", required = false) String token) {
        return extractField("topProducts", token);
    }

    @GetMapping("/originSales")
    public Result<?> getOriginSales(@RequestHeader(value = "Authorization", required = false) String token) {
        return extractField("originSales", token);
    }

    @GetMapping("/ratingDistribution")
    public Result<?> getRatingDistribution(@RequestHeader(value = "Authorization", required = false) String token) {
        return extractField("ratingDistribution", token);
    }

    @GetMapping("/merchantRating")
    public Result<?> getMerchantRating(@RequestHeader(value = "Authorization", required = false) String token) {
        return extractField("merchantRating", token);
    }

    @GetMapping("/userTrend")
    public Result<?> getUserTrend(@RequestHeader(value = "Authorization", required = false) String token) {
        return extractField("userTrend", token);
    }

    private Result<?> extractField(String fieldName, String token) {
        Result<Map<String, Object>> r = dashboardService.getDashboardData(resolveMerchantId(token));
        Object data = r.getData().get(fieldName);
        return Result.success(data);
    }
}
