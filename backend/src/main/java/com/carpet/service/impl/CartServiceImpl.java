package com.carpet.service.impl;

import com.carpet.common.Result;
import com.carpet.entity.Cart;
import com.carpet.mapper.CartMapper;
import com.carpet.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 购物车服务实现类
 */
@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartMapper cartMapper;

    @Override
    public Result<List<Cart>> getCartList(Long userId) {
        List<Cart> list = cartMapper.findByUserId(userId);
        return Result.success(list);
    }

    @Override
    public Result<?> addToCart(Long userId, Long productId, Integer quantity) {
        // 检查是否已在购物车中
        Cart existCart = cartMapper.findByUserAndProduct(userId, productId);
        if (existCart != null) {
            // 已存在则更新数量
            cartMapper.updateQuantity(existCart.getId(), existCart.getQuantity() + quantity);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setQuantity(quantity);
            cartMapper.insert(cart);
        }
        return Result.success("已添加到购物车");
    }

    @Override
    public Result<?> updateQuantity(Long id, Integer quantity) {
        cartMapper.updateQuantity(id, quantity);
        return Result.success("数量已更新");
    }

    @Override
    public Result<?> removeFromCart(Long id) {
        cartMapper.deleteById(id);
        return Result.success("已从购物车移除");
    }

    @Override
    public Result<?> clearCart(Long userId) {
        cartMapper.deleteByUserId(userId);
        return Result.success("购物车已清空");
    }
}
