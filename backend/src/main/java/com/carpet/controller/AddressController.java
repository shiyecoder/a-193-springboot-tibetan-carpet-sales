package com.carpet.controller;

import com.carpet.common.Result;
import com.carpet.entity.Address;
import com.carpet.service.AddressService;
import com.carpet.service.impl.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 收货地址控制器
 */
@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    /** 从Token获取用户ID */
    private Long getUserId(String token) {
        if (token == null || token.isEmpty()) return null;
        return UserServiceImpl.getUserIdByToken(token);
    }

    /** 获取当前用户地址列表 */
    @GetMapping("/list")
    public Result<?> getAddressList(@RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        if (userId == null) return Result.error("未登录");
        return addressService.getAddressList(userId);
    }

    /** 添加地址 */
    @PostMapping("/add")
    public Result<?> addAddress(@RequestBody Address address,
                                @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        if (userId == null) return Result.error("未登录");
        address.setUserId(userId);
        return addressService.addAddress(address);
    }

    /** 更新地址 */
    @PutMapping("/update")
    public Result<?> updateAddress(@RequestBody Address address) {
        return addressService.updateAddress(address);
    }

    /** 删除地址 */
    @DeleteMapping("/{id}")
    public Result<?> deleteAddress(@PathVariable Long id) {
        return addressService.deleteAddress(id);
    }
}
