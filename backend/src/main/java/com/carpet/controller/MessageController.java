package com.carpet.controller;

import com.carpet.common.Result;
import com.carpet.service.MessageService;
import com.carpet.service.impl.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/api/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    private Long getUserId(String token) {
        if (token == null || token.isEmpty()) return null;
        return UserServiceImpl.getUserIdByToken(token);
    }

    /** 发送消息 */
    @PostMapping("/send")
    public Result<?> send(@RequestBody Map<String, Object> params,
                          @RequestHeader(value = "Authorization", required = false) String token) {
        Long fromUserId = getUserId(token);
        if (fromUserId == null) return Result.error("未登录");
        Long toUserId = params.get("toUserId") != null ? Long.parseLong(params.get("toUserId").toString()) : null;
        Long productId = params.get("productId") != null && !"".equals(params.get("productId").toString())
                ? Long.parseLong(params.get("productId").toString()) : null;
        String content = params.get("content") != null ? params.get("content").toString() : "";
        return messageService.send(fromUserId, toUserId, productId, content);
    }

    /** 会话列表 */
    @GetMapping("/conversations")
    public Result<?> conversations(@RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        if (userId == null) return Result.error("未登录");
        return messageService.getConversationList(userId);
    }

    /** 与指定用户的会话明细 */
    @GetMapping("/conversation/{otherUserId}")
    public Result<?> conversation(@PathVariable Long otherUserId,
                                   @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        if (userId == null) return Result.error("未登录");
        return messageService.getConversation(userId, otherUserId);
    }

    /** 标记某会话已读 */
    @PutMapping("/read/{otherUserId}")
    public Result<?> markRead(@PathVariable Long otherUserId,
                               @RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        if (userId == null) return Result.error("未登录");
        return messageService.markAsRead(userId, otherUserId);
    }

    /** 未读总数 */
    @GetMapping("/unread/count")
    public Result<?> unreadCount(@RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserId(token);
        if (userId == null) return Result.success(0L);
        return messageService.countUnread(userId);
    }
}
