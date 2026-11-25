package com.carpet.controller;

import com.carpet.common.Result;
import com.carpet.entity.User;
import com.carpet.mapper.UserMapper;
import com.carpet.service.impl.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 调试接口：/api/debug/whoami 用于排查鉴权问题
 */
@RestController
@RequestMapping("/api/debug")
public class DebugController {

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/whoami")
    public Result<?> whoami(@RequestHeader(value = "Authorization", required = false) String token) {
        Map<String, Object> data = new HashMap<>();
        data.put("rawToken", token);
        Long uid = UserServiceImpl.getUserIdByToken(token);
        data.put("parsedUserId", uid);
        if (uid != null) {
            User u = userMapper.findById(uid);
            if (u != null) {
                data.put("username", u.getUsername());
                data.put("nickname", u.getNickname());
                data.put("role", u.getRole());
            } else {
                data.put("warn", "userId 解析成功但数据库无此用户");
            }
        }
        return Result.success(data);
    }
}
