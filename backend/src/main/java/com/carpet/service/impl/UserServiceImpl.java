package com.carpet.service.impl;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.User;
import com.carpet.mapper.UserMapper;
import com.carpet.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    /** Token存储（内存方式，简化实现） */
    private static final Map<String, Long> TOKEN_MAP = new ConcurrentHashMap<>();

    @Override
    public Result<?> register(User user) {
        // 检查用户名是否存在
        User existUser = userMapper.findByUsername(user.getUsername());
        if (existUser != null) {
            return Result.error("用户名已存在");
        }
        // 设置默认值
        if (user.getRole() == null) {
            user.setRole(2); // 默认消费者
        }
        user.setStatus(1);
        if (user.getNickname() == null || user.getNickname().isEmpty()) {
            user.setNickname(user.getUsername());
        }
        userMapper.insert(user);
        return Result.success("注册成功");
    }

    @Override
    public Result<User> login(String username, String password) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!password.equals(user.getPassword())) {
            return Result.error("密码错误");
        }
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        // 生成Token：格式 "<userId>-<uuid>"，便于后端重启后仍能从 token 解析出用户ID
        String token = user.getId() + "-" + UUID.randomUUID().toString().replace("-", "");
        TOKEN_MAP.put(token, user.getId());
        user.setToken(token);
        user.setPassword(null); // 不返回密码
        return Result.success("登录成功", user);
    }

    @Override
    public Result<User> getUserInfo(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        user.setPassword(null);
        return Result.success(user);
    }

    @Override
    public Result<?> updateUser(User user) {
        userMapper.update(user);
        return Result.success("更新成功");
    }

    @Override
    public Result<?> changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.findById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!oldPassword.equals(user.getPassword())) {
            return Result.error("原密码错误");
        }
        User updateUser = new User();
        updateUser.setId(userId);
        updateUser.setPassword(newPassword);
        userMapper.update(updateUser);
        return Result.success("密码修改成功");
    }

    @Override
    public Result<?> resetPassword(String username, String phone, String email, String newPassword) {
        if (username == null || username.isEmpty()) {
            return Result.error("请输入用户名");
        }
        if ((phone == null || phone.isEmpty()) && (email == null || email.isEmpty())) {
            return Result.error("请输入手机号或邮箱用于身份验证");
        }
        if (newPassword == null || newPassword.length() < 6) {
            return Result.error("新密码至少6位");
        }
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 校验手机号或邮箱（任一匹配即可）
        boolean phoneMatch = phone != null && !phone.isEmpty() && phone.equals(user.getPhone());
        boolean emailMatch = email != null && !email.isEmpty() && email.equalsIgnoreCase(user.getEmail());
        if (!phoneMatch && !emailMatch) {
            return Result.error("身份验证失败：手机号或邮箱与账户不匹配");
        }
        User updateUser = new User();
        updateUser.setId(user.getId());
        updateUser.setPassword(newPassword);
        userMapper.update(updateUser);
        return Result.success("密码已重置，请使用新密码登录");
    }

    @Override
    public Result<PageResult<User>> getUserPage(String keyword, Integer role, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<User> list = userMapper.findPage(keyword, role, offset, pageSize);
        long total = userMapper.countTotal(keyword, role);
        // 清除密码
        list.forEach(u -> u.setPassword(null));
        return Result.success(new PageResult<>(total, list, pageNum, pageSize));
    }

    @Override
    public Result<?> updateStatus(Long id, Integer status) {
        userMapper.updateStatus(id, status);
        return Result.success("状态更新成功");
    }

    /**
     * 根据Token获取用户ID（供拦截器使用）
     * 优先查 TOKEN_MAP；后端重启后内存丢失时从 token 前缀解析 userId。
     */
    public static Long getUserIdByToken(String token) {
        if (token == null) return null;
        token = token.trim();
        if (token.isEmpty()) return null;
        // 兼容 "Bearer xxx" 形式
        if (token.startsWith("Bearer ")) token = token.substring(7).trim();
        Long uid = TOKEN_MAP.get(token);
        if (uid != null) return uid;
        // 兼容：从 "<userId>-xxx" 格式中提取 userId
        int dash = token.indexOf('-');
        if (dash > 0) {
            try {
                Long parsed = Long.parseLong(token.substring(0, dash));
                TOKEN_MAP.put(token, parsed);
                return parsed;
            } catch (NumberFormatException ignored) { }
        }
        return null;
    }
}
