package com.carpet.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 商品实体类
 */
@Data
public class Product {
    /** 商品ID */
    private Long id;
    /** 商品名称 */
    private String name;
    /** 分类ID */
    private Long categoryId;
    /** 材质 */
    private String material;
    /** 图案风格 */
    private String pattern;
    /** 产地 */
    private String origin;
    /** 价格 */
    private BigDecimal price;
    /** 库存 */
    private Integer stock;
    /** 商品描述 */
    private String description;
    /** 封面图片 */
    private String coverImage;
    /** 商品图片(JSON数组) */
    private String images;
    /** 状态：0-下架 1-上架 */
    private Integer status;
    /** 商家ID */
    private Long merchantId;
    /** 销量 */
    private Integer sales;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 分类名称（关联查询用） */
    private String categoryName;
    /** 商家名称（关联查询用） */
    private String merchantName;
}
