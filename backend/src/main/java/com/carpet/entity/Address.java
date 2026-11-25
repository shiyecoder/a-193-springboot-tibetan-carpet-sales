package com.carpet.entity;

import lombok.Data;
import java.util.Date;

/**
 * 收货地址实体类
 */
@Data
public class Address {
    /** 地址ID */
    private Long id;
    /** 用户ID */
    private Long userId;
    /** 收货人 */
    private String name;
    /** 联系电话 */
    private String phone;
    /** 省 */
    private String province;
    /** 市 */
    private String city;
    /** 区 */
    private String district;
    /** 详细地址 */
    private String detail;
    /** 是否默认：0-否 1-是 */
    private Integer isDefault;
    /** 创建时间 */
    private Date createTime;
}
