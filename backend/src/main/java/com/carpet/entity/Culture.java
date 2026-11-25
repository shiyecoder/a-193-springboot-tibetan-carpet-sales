package com.carpet.entity;

import lombok.Data;
import java.util.Date;

/**
 * 文化知识实体类
 */
@Data
public class Culture {
    /** 文化ID */
    private Long id;
    /** 标题 */
    private String title;
    /** 内容 */
    private String content;
    /** 封面图片 */
    private String coverImage;
    /** 分类：历史/工艺/纹样/产地 */
    private String category;
    /** 状态：0-隐藏 1-显示 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
}
