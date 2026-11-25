package com.carpet.service;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {
    /** 用户注册 */
    Result<?> register(User user);
    /** 用户登录 */
    Result<User> login(String username, String password);
    /** 获取用户信息 */
    Result<User> getUserInfo(Long userId);
    /** 更新用户信息 */
    Result<?> updateUser(User user);
    /** 修改密码 */
    Result<?> changePassword(Long userId, String oldPassword, String newPassword);
    /** 找回密码（凭用户名+手机号或邮箱重置密码） */
    Result<?> resetPassword(String username, String phone, String email, String newPassword);
    /** 分页查询用户列表（管理后台） */
    Result<PageResult<User>> getUserPage(String keyword, Integer role, int pageNum, int pageSize);
    /** 更新用户状态 */
    Result<?> updateStatus(Long id, Integer status);
}
