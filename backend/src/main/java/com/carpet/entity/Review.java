package com.carpet.entity;

import lombok.Data;
import java.util.Date;

/**
 * 评价实体类
 */
@Data
public class Review {
    /** 评价ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 商品ID */
    private Long productId;
    /** 订单ID */
    private Long orderId;
    /** 评分1-5 */
    private Integer rating;
    /** 评价内容 */
    private String content;
    /** 评价图片(JSON数组) */
    private String images;
    /** 商家回复 */
    private String reply;
    /** 创建时间 */
    private Date createTime;
    /** 用户名（关联查询） */
    private String username;
    /** 用户头像（关联查询） */
    private String userAvatar;
    /** 商品名称（关联查询） */
    private String productName;
    /** 商品所属商家ID（关联查询） */
    private Long merchantId;
    /** 商家名称（关联查询） */
    private String merchantName;
}
