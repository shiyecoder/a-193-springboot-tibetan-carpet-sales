package com.carpet.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 购物车实体类
 */
@Data
public class Cart {
    /** 购物车ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 商品ID */
    private Long productId;
    /** 数量 */
    private Integer quantity;
    /** 创建时间 */
    private Date createTime;
    /** 商品名称（关联查询） */
    private String productName;
    /** 商品封面图（关联查询） */
    private String productImage;
    /** 商品价格（关联查询） */
    private BigDecimal productPrice;
    /** 商品库存（关联查询） */
    private Integer productStock;
}
