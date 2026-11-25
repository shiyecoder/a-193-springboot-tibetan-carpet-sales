package com.carpet.controller;

import com.carpet.common.Result;
import com.carpet.service.CartService;
import com.carpet.service.impl.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 购物车控制器
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    /** 从Token获取用户ID */
    private Long getUserId(String token) {
        if (token == null || token.isEmpty()) return null;
        return UserServiceImpl.getUserIdByToken(token);
    }

    /** 获取购物车列表 */
    @GetMapping("/list")
    public Result<?> getCartList(@RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        if (userId == null) return Result.error("未登录");
        return cartService.getCartList(userId);
    }

    /** 添加商品到购物车 */
    @PostMapping("/add")
    public Result<?> addToCart(@RequestBody Map<String, Object> params,
                               @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        if (userId == null) return Result.error("未登录");
        Long productId = Long.parseLong(params.get("productId").toString());
        Integer quantity = params.get("quantity") != null ? Integer.parseInt(params.get("quantity").toString()) : 1;
        return cartService.addToCart(userId, productId, quantity);
    }

    /** 更新购物车数量 */
    @PutMapping("/update")
    public Result<?> updateQuantity(@RequestBody Map<String, Object> params) {
        Long id = Long.parseLong(params.get("id").toString());
        Integer quantity = Integer.parseInt(params.get("quantity").toString());
        return cartService.updateQuantity(id, quantity);
    }

    /** 从购物车删除 */
    @DeleteMapping("/{id}")
    public Result<?> removeFromCart(@PathVariable Long id) {
        return cartService.removeFromCart(id);
    }

    /** 清空购物车 */
    @DeleteMapping("/clear")
    public Result<?> clearCart(@RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        if (userId == null) return Result.error("未登录");
        return cartService.clearCart(userId);
    }
}
