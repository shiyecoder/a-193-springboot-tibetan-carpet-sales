package com.carpet.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 消息实体（消费者与商家沟通）
 */
@Data
public class Message {
    private Long id;
    private Long fromUserId;
    private Long toUserId;
    private Long productId;
    private String content;
    /** 0-未读 1-已读 */
    private Integer isRead;
    private LocalDateTime createTime;

    // 关联展示字段
    private String fromUsername;
    private String fromNickname;
    private String fromAvatar;
    private String toUsername;
    private String toNickname;
    private String toAvatar;
    private String productName;
    private String productImage;
}
