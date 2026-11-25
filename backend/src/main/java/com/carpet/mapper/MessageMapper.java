package com.carpet.mapper;

import com.carpet.entity.Message;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 消息 Mapper
 */
public interface MessageMapper {
    /** 插入消息 */
    int insert(Message message);

    /** 获取两人之间的所有消息（按时间升序） */
    List<Message> findConversation(@Param("userA") Long userA, @Param("userB") Long userB);

    /** 获取某用户的会话列表（每个对话方一条最新消息 + 未读数） */
    List<Map<String, Object>> findConversationList(@Param("userId") Long userId);

    /** 标记 from→to 的所有消息为已读 */
    int markAsRead(@Param("fromUserId") Long fromUserId, @Param("toUserId") Long toUserId);

    /** 当前用户未读消息总数 */
    long countUnread(@Param("userId") Long userId);
}
