package com.carpet.entity;

import lombok.Data;
import java.util.Date;

/**
 * 商品分类实体类
 */
@Data
public class Category {
    /** 分类ID */
    private Long id;
    /** 分类名称 */
    private String name;
    /** 分类描述 */
    private String description;
    /** 排序 */
    private Integer sort;
    /** 状态：0-禁用 1-正常 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
}
