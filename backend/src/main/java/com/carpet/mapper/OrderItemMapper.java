package com.carpet.mapper;

import com.carpet.entity.OrderItem;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 订单项Mapper接口
 */
public interface OrderItemMapper {
    /** 根据订单ID查询订单项 */
    List<OrderItem> findByOrderId(@Param("orderId") Long orderId);
    /** 批量插入订单项 */
    int batchInsert(@Param("items") List<OrderItem> items);
}
