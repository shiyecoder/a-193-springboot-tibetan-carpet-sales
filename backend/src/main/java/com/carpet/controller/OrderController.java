package com.carpet.controller;

import com.carpet.common.Result;
import com.carpet.entity.User;
import com.carpet.mapper.UserMapper;
import com.carpet.service.OrderService;
import com.carpet.service.impl.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;
    @Autowired
    private UserMapper userMapper;

    /** 从Token获取用户ID */
    private Long getUserId(String token) {
        if (token == null || token.isEmpty()) return null;
        return UserServiceImpl.getUserIdByToken(token);
    }

    /** 创建订单 */
    @PostMapping("/create")
    public Result<?> createOrder(@RequestBody Map<String, Object> params,
                                  @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        if (userId == null) return Result.error("未登录");
        Long addressId = Long.parseLong(params.get("addressId").toString());
        String remark = params.get("remark") != null ? params.get("remark").toString() : "";
        // 从cartItemIds获取购物车条目
        @SuppressWarnings("unchecked")
        List<Number> cartIdNums = (List<Number>) params.get("cartItemIds");
        List<Long> cartIds = new java.util.ArrayList<>();
        if (cartIdNums != null) {
            for (Number n : cartIdNums) cartIds.add(n.longValue());
        }
        return orderService.createOrder(userId, addressId, cartIds, remark);
    }

    /** 我的订单（当前用户） */
    @GetMapping("/my")
    public Result<?> getMyOrders(@RequestParam(required = false) Integer status,
                                  @RequestParam(defaultValue = "1") int pageNum,
                                  @RequestParam(defaultValue = "10") int pageSize,
                                  @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        if (userId == null) return Result.error("未登录");
        return orderService.getOrderPage(userId, null, status, "", pageNum, pageSize);
    }

    /** 订单列表（管理后台 / 商家） */
    @GetMapping("/list")
    public Result<?> getOrderList(@RequestParam(required = false) Integer status,
                                   @RequestParam(defaultValue = "") String orderNo,
                                   @RequestParam(defaultValue = "1") int pageNum,
                                   @RequestParam(defaultValue = "10") int pageSize,
                                   @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        Long merchantId = null;
        if (userId != null) {
            User u = userMapper.findById(userId);
            if (u != null && u.getRole() != null && u.getRole() == 1) {
                merchantId = userId; // 商家只看自己订单
            }
        }
        return orderService.getOrderPage(null, merchantId, status, orderNo, pageNum, pageSize);
    }

    /** 订单详情 */
    @GetMapping("/{id}")
    public Result<?> getOrderDetail(@PathVariable Long id) {
        return orderService.getOrderDetail(id);
    }

    /** 支付订单 */
    @PutMapping("/pay/{id}")
    public Result<?> payOrder(@PathVariable Long id) {
        return orderService.payOrder(id);
    }

    /** 发货 */
    @PutMapping("/ship/{id}")
    public Result<?> shipOrder(@PathVariable Long id,
                                @RequestBody(required = false) Map<String, Object> body,
                                @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        if (userId == null) return Result.error("未登录");
        User u = userMapper.findById(userId);
        Integer role = u != null ? u.getRole() : null;
        String shippingCompany = body != null && body.get("shippingCompany") != null ? body.get("shippingCompany").toString() : "";
        String trackingNo = body != null && body.get("trackingNo") != null ? body.get("trackingNo").toString() : "";
        return orderService.shipOrder(id, userId, role, shippingCompany, trackingNo);
    }

    /** 确认收货 */
    @PutMapping("/receive/{id}")
    public Result<?> confirmReceive(@PathVariable Long id) {
        return orderService.confirmOrder(id);
    }

    /** 取消订单 */
    @PutMapping("/cancel/{id}")
    public Result<?> cancelOrder(@PathVariable Long id) {
        return orderService.cancelOrder(id);
    }

    /** 删除订单 */
    @DeleteMapping("/{id}")
    public Result<?> deleteOrder(@PathVariable Long id) {
        return orderService.cancelOrder(id); // 简化处理：删除等同于取消
    }
}
