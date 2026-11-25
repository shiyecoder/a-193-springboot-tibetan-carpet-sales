package com.carpet.entity;

import lombok.Data;
import java.util.Date;

/**
 * 公告实体类
 */
@Data
public class Announcement {
    /** 公告ID */
    private Long id;
    /** 公告标题 */
    private String title;
    /** 公告内容 */
    private String content;
    /** 状态：0-隐藏 1-显示 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
}
