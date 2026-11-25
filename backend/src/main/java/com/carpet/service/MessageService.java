package com.carpet.service;

import com.carpet.common.Result;
import com.carpet.entity.Message;
import java.util.List;
import java.util.Map;

/**
 * 消息服务接口
 */
public interface MessageService {
    /** 发送消息 */
    Result<?> send(Long fromUserId, Long toUserId, Long productId, String content);

    /** 获取与指定用户的会话内容 */
    Result<List<Message>> getConversation(Long currentUserId, Long otherUserId);

    /** 获取当前用户的会话列表 */
    Result<List<Map<String, Object>>> getConversationList(Long currentUserId);

    /** 标记某会话为已读 */
    Result<?> markAsRead(Long currentUserId, Long otherUserId);

    /** 当前用户未读总数 */
    Result<Long> countUnread(Long currentUserId);
}
