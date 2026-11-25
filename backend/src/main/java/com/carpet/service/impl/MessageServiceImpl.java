package com.carpet.service.impl;

import com.carpet.common.Result;
import com.carpet.entity.Message;
import com.carpet.entity.User;
import com.carpet.mapper.MessageMapper;
import com.carpet.mapper.UserMapper;
import com.carpet.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 消息服务实现
 */
@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    public Result<?> send(Long fromUserId, Long toUserId, Long productId, String content) {
        if (fromUserId == null) return Result.error("未登录");
        if (toUserId == null) return Result.error("接收人不能为空");
        if (fromUserId.equals(toUserId)) return Result.error("不能给自己发送消息");
        if (content == null || content.trim().isEmpty()) return Result.error("消息内容不能为空");
        User to = userMapper.findById(toUserId);
        if (to == null) return Result.error("接收人不存在");

        Message msg = new Message();
        msg.setFromUserId(fromUserId);
        msg.setToUserId(toUserId);
        msg.setProductId(productId);
        msg.setContent(content.trim());
        messageMapper.insert(msg);
        return Result.success("发送成功", msg);
    }

    @Override
    public Result<List<Message>> getConversation(Long currentUserId, Long otherUserId) {
        if (currentUserId == null) return Result.error("未登录");
        List<Message> list = messageMapper.findConversation(currentUserId, otherUserId);
        // 自动标记为已读（对方发给我的）
        messageMapper.markAsRead(otherUserId, currentUserId);
        return Result.success(list);
    }

    @Override
    public Result<List<Map<String, Object>>> getConversationList(Long currentUserId) {
        if (currentUserId == null) return Result.error("未登录");
        return Result.success(messageMapper.findConversationList(currentUserId));
    }

    @Override
    public Result<?> markAsRead(Long currentUserId, Long otherUserId) {
        if (currentUserId == null) return Result.error("未登录");
        messageMapper.markAsRead(otherUserId, currentUserId);
        return Result.success();
    }

    @Override
    public Result<Long> countUnread(Long currentUserId) {
        if (currentUserId == null) return Result.success(0L);
        return Result.success(messageMapper.countUnread(currentUserId));
    }
}
