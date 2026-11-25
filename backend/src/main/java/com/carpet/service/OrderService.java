package com.carpet.service;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.Order;
import java.util.List;

/**
 * 订单服务接口
 */
public interface OrderService {
    /** 创建订单（从购物车，按商家拆单） */
    Result<?> createOrder(Long userId, Long addressId, List<Long> cartIds, String remark);
    /** 获取订单详情 */
    Result<Order> getOrderDetail(Long id);
    /** 分页查询订单 */
    Result<PageResult<Order>> getOrderPage(Long userId, Long merchantId, Integer status, String keyword, int pageNum, int pageSize);
    /** 支付订单（模拟） */
    Result<?> payOrder(Long id);
    /** 发货（仅订单所属商家或管理员可操作） */
    Result<?> shipOrder(Long id, Long currentUserId, Integer currentRole,
                        String shippingCompany, String trackingNo);
    /** 确认收货 */
    Result<?> confirmOrder(Long id);
    /** 取消订单 */
    Result<?> cancelOrder(Long id);
}
