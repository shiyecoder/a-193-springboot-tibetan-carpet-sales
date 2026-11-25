package com.carpet.mapper;

import com.carpet.entity.Cart;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 购物车Mapper接口
 */
public interface CartMapper {
    /** 查询用户购物车列表 */
    List<Cart> findByUserId(@Param("userId") Long userId);
    /** 查询购物车指定商品 */
    Cart findByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);
    /** 根据ID查询 */
    Cart findById(@Param("id") Long id);
    /** 插入 */
    int insert(Cart cart);
    /** 更新数量 */
    int updateQuantity(@Param("id") Long id, @Param("quantity") int quantity);
    /** 删除 */
    int deleteById(@Param("id") Long id);
    /** 清空用户购物车 */
    int deleteByUserId(@Param("userId") Long userId);
    /** 批量删除 */
    int deleteByIds(@Param("ids") List<Long> ids);
}
