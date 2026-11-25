package com.carpet.service;

import com.carpet.common.Result;
import com.carpet.entity.Cart;
import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService {
    /** 获取用户购物车列表 */
    Result<List<Cart>> getCartList(Long userId);
    /** 添加商品到购物车 */
    Result<?> addToCart(Long userId, Long productId, Integer quantity);
    /** 更新购物车数量 */
    Result<?> updateQuantity(Long id, Integer quantity);
    /** 从购物车删除 */
    Result<?> removeFromCart(Long id);
    /** 清空购物车 */
    Result<?> clearCart(Long userId);
}
