package com.carpet.service.impl;

import com.alibaba.fastjson.JSON;
import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.*;
import com.carpet.mapper.*;
import com.carpet.service.OrderService;
import com.carpet.util.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * 订单服务实现类
 */
@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private CartMapper cartMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private AddressMapper addressMapper;

    @Override
    @Transactional
    public Result<?> createOrder(Long userId, Long addressId, List<Long> cartIds, String remark) {
        // 获取收货地址
        Address address = addressMapper.findById(addressId);
        if (address == null) {
            return Result.error("收货地址不存在");
        }

        // 获取购物车商品
        List<Cart> cartItems = new ArrayList<>();
        for (Long cartId : cartIds) {
            Cart cart = cartMapper.findById(cartId);
            if (cart != null) {
                cartItems.add(cart);
            }
        }
        if (cartItems.isEmpty()) {
            return Result.error("购物车中没有选中的商品");
        }

        // 预先校验库存 + 按商家分组
        Map<Long, List<Cart>> merchantGroups = new LinkedHashMap<>();
        Map<Long, Product> productCache = new HashMap<>();
        for (Cart cart : cartItems) {
            Product product = productMapper.findById(cart.getProductId());
            if (product == null) {
                return Result.error("商品不存在或已下架");
            }
            if (product.getStock() < cart.getQuantity()) {
                return Result.error("商品 " + product.getName() + " 库存不足");
            }
            productCache.put(product.getId(), product);
            Long mId = product.getMerchantId();
            merchantGroups.computeIfAbsent(mId, k -> new ArrayList<>()).add(cart);
        }

        // 地址快照
        Map<String, String> addrMap = new HashMap<>();
        addrMap.put("name", address.getName());
        addrMap.put("phone", address.getPhone());
        addrMap.put("address", address.getProvince() + address.getCity() + address.getDistrict() + address.getDetail());
        String addressJson = JSON.toJSONString(addrMap);

        // 按商家拆单：每个商家生成一个订单
        List<Order> createdOrders = new ArrayList<>();
        for (Map.Entry<Long, List<Cart>> entry : merchantGroups.entrySet()) {
            Long merchantId = entry.getKey();
            List<Cart> group = entry.getValue();

            BigDecimal totalAmount = BigDecimal.ZERO;
            List<OrderItem> orderItems = new ArrayList<>();
            for (Cart cart : group) {
                Product product = productCache.get(cart.getProductId());
                BigDecimal itemTotal = product.getPrice().multiply(new BigDecimal(cart.getQuantity()));
                totalAmount = totalAmount.add(itemTotal);

                OrderItem item = new OrderItem();
                item.setProductId(product.getId());
                item.setProductName(product.getName());
                item.setProductImage(product.getCoverImage());
                item.setPrice(product.getPrice());
                item.setQuantity(cart.getQuantity());
                orderItems.add(item);
            }

            Order order = new Order();
            order.setOrderNo(DateUtils.generateOrderNo());
            order.setUserId(userId);
            order.setMerchantId(merchantId);
            order.setTotalAmount(totalAmount);
            order.setStatus(0);
            order.setAddressInfo(addressJson);
            order.setRemark(remark);
            orderMapper.insert(order);

            for (OrderItem item : orderItems) {
                item.setOrderId(order.getId());
            }
            orderItemMapper.batchInsert(orderItems);
            createdOrders.add(order);
        }

        // 扣减库存、增加销量
        for (Cart cart : cartItems) {
            productMapper.updateStock(cart.getProductId(), cart.getQuantity());
            productMapper.addSales(cart.getProductId(), cart.getQuantity());
        }

        // 删除购物车中的已下单商品
        cartMapper.deleteByIds(cartIds);

        Map<String, Object> resp = new HashMap<>();
        resp.put("orders", createdOrders);
        resp.put("count", createdOrders.size());
        // 兼容老前端：返回第一笔订单
        if (!createdOrders.isEmpty()) {
            resp.put("id", createdOrders.get(0).getId());
            resp.put("orderNo", createdOrders.get(0).getOrderNo());
        }
        String msg = createdOrders.size() > 1 ? "订单已按商家拆分为 " + createdOrders.size() + " 笔" : "订单创建成功";
        return Result.success(msg, resp);
    }

    @Override
    public Result<Order> getOrderDetail(Long id) {
        Order order = orderMapper.findById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        // 查询订单项
        List<OrderItem> items = orderItemMapper.findByOrderId(id);
        order.setItems(items);
        return Result.success(order);
    }

    @Override
    public Result<PageResult<Order>> getOrderPage(Long userId, Long merchantId, Integer status, String keyword,
                                                   int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Order> list = orderMapper.findPage(userId, merchantId, status, keyword, offset, pageSize);
        long total = orderMapper.countTotal(userId, merchantId, status, keyword);
        // 查询每个订单的订单项
        for (Order order : list) {
            List<OrderItem> items = orderItemMapper.findByOrderId(order.getId());
            order.setItems(items);
        }
        return Result.success(new PageResult<>(total, list, pageNum, pageSize));
    }

    @Override
    public Result<?> payOrder(Long id) {
        Order order = orderMapper.findById(id);
        if (order == null) return Result.error("订单不存在");
        if (order.getStatus() != 0) return Result.error("订单状态异常");
        orderMapper.updateStatus(id, 1);
        return Result.success("支付成功");
    }

    @Override
    public Result<?> shipOrder(Long id, Long currentUserId, Integer currentRole,
                                String shippingCompany, String trackingNo) {
        Order order = orderMapper.findById(id);
        if (order == null) return Result.error("订单不存在");
        if (order.getStatus() != 1) return Result.error("订单状态异常");
        if (trackingNo == null || trackingNo.trim().isEmpty()) {
            return Result.error("请填写快递单号");
        }
        // 权限校验：商家只能给自己的订单发货；管理员任意
        if (currentRole != null && currentRole == 1) {
            if (order.getMerchantId() == null || !order.getMerchantId().equals(currentUserId)) {
                return Result.error("无权操作：该订单不属于您的商品");
            }
        }
        orderMapper.updateShipping(id, shippingCompany == null ? "" : shippingCompany.trim(), trackingNo.trim());
        return Result.success("发货成功");
    }

    @Override
    public Result<?> confirmOrder(Long id) {
        Order order = orderMapper.findById(id);
        if (order == null) return Result.error("订单不存在");
        if (order.getStatus() != 2) return Result.error("订单状态异常");
        orderMapper.updateStatus(id, 3);
        return Result.success("确认收货成功");
    }

    @Override
    public Result<?> cancelOrder(Long id) {
        Order order = orderMapper.findById(id);
        if (order == null) return Result.error("订单不存在");
        if (order.getStatus() > 1) return Result.error("订单已发货，无法取消");
        orderMapper.updateStatus(id, 4);
        return Result.success("订单已取消");
    }
}
