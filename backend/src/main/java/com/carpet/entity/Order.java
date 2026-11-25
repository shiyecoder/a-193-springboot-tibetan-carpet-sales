package com.carpet.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 订单实体类
 */
@Data
public class Order {
    /** 订单ID */
    private Long id;
    /** 订单编号 */
    private String orderNo;
    /** 用户ID */
    private Long userId;
    /** 商家ID（同商家拆单后冗余） */
    private Long merchantId;
    /** 订单总额 */
    private BigDecimal totalAmount;
    /** 状态：0-待付款 1-已付款 2-已发货 3-已完成 4-已取消 */
    private Integer status;
    /** 收货地址快照(JSON) */
    private String addressInfo;
    /** 备注 */
    private String remark;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** 用户名（关联查询） */
    private String username;
    /** 商家名称（关联查询） */
    private String merchantName;
    /** 快递公司 */
    private String shippingCompany;
    /** 快递单号 */
    private String trackingNo;
    /** 发货时间 */
    private Date shipTime;
    /** 订单项列表（关联查询） */
    private List<OrderItem> items;
}
