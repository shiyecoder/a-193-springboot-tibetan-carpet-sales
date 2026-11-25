package com.carpet.mapper;

import com.carpet.entity.Order;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 订单Mapper接口
 */
public interface OrderMapper {
    /** 根据ID查询 */
    Order findById(@Param("id") Long id);
    /** 根据订单号查询 */
    Order findByOrderNo(@Param("orderNo") String orderNo);
    /** 插入订单 */
    int insert(Order order);
    /** 更新订单状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    /** 发货：更新状态+快递信息 */
    int updateShipping(@Param("id") Long id,
                       @Param("shippingCompany") String shippingCompany,
                       @Param("trackingNo") String trackingNo);
    /** 分页查询（用户/管理员/商家） */
    List<Order> findPage(@Param("userId") Long userId, @Param("merchantId") Long merchantId,
                         @Param("status") Integer status,
                         @Param("keyword") String keyword,
                         @Param("offset") int offset, @Param("pageSize") int pageSize);
    /** 查询总数 */
    long countTotal(@Param("userId") Long userId, @Param("merchantId") Long merchantId,
                    @Param("status") Integer status,
                    @Param("keyword") String keyword);
    /** 各状态订单数统计 */
    List<Map<String, Object>> countByStatus(@Param("merchantId") Long merchantId);
    /** 最近days天每天销售额 */
    List<Map<String, Object>> countRecentSales(@Param("days") int days, @Param("merchantId") Long merchantId);
    /** 总销售额 */
    Map<String, Object> totalSales(@Param("merchantId") Long merchantId);
}
