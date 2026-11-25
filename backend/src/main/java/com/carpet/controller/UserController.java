package com.carpet.controller;

import com.carpet.common.Result;
import com.carpet.entity.User;
import com.carpet.service.UserService;
import com.carpet.service.impl.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /** 从请求头Token获取当前用户ID */
    private Long getCurrentUserId(String token) {
        if (token == null || token.isEmpty()) return null;
        return UserServiceImpl.getUserIdByToken(token);
    }

    /** 用户注册 */
    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        return userService.register(user);
    }

    /** 用户登录 */
    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> params) {
        return userService.login(params.get("username"), params.get("password"));
    }

    /** 获取当前用户信息 */
    @GetMapping("/info")
    public Result<?> getUserInfo(@RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getCurrentUserId(token);
        if (userId == null) return Result.error("未登录");
        return userService.getUserInfo(userId);
    }

    /** 更新用户信息 */
    @PutMapping("/update")
    public Result<?> updateUser(@RequestBody User user,
                                @RequestHeader(value = "Authorization", required = false) String token) {
        if (user.getId() == null) {
            Long userId = getCurrentUserId(token);
            if (userId != null) user.setId(userId);
        }
        return userService.updateUser(user);
    }

    /** 修改密码 */
    @PutMapping("/password")
    public Result<?> changePassword(@RequestBody Map<String, String> params,
                                    @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = params.containsKey("userId") ? Long.parseLong(params.get("userId")) : getCurrentUserId(token);
        if (userId == null) return Result.error("未登录");
        return userService.changePassword(userId, params.get("oldPassword"), params.get("newPassword"));
    }

    /** 找回密码（无需登录） */
    @PostMapping("/resetPassword")
    public Result<?> resetPassword(@RequestBody Map<String, String> params) {
        return userService.resetPassword(
                params.get("username"),
                params.get("phone"),
                params.get("email"),
                params.get("newPassword")
        );
    }

    /** 用户列表（管理后台） */
    @GetMapping("/list")
    public Result<?> getUserList(@RequestParam(defaultValue = "") String keyword,
                                 @RequestParam(required = false) Integer role,
                                 @RequestParam(defaultValue = "1") int pageNum,
                                 @RequestParam(defaultValue = "10") int pageSize) {
        return userService.getUserPage(keyword, role, pageNum, pageSize);
    }

    /** 删除用户 */
    @DeleteMapping("/{id}")
    public Result<?> deleteUser(@PathVariable Long id) {
        return userService.updateStatus(id, -1);
    }
}
