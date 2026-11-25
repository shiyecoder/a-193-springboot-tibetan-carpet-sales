package com.carpet.entity;

import lombok.Data;
import java.util.Date;

/**
 * 用户实体类
 */
@Data
public class User {
    /** 用户ID */
    private Long id;
    /** 用户名 */
    private String username;
    /** 密码 */
    private String password;
    /** 昵称 */
    private String nickname;
    /** 头像路径 */
    private String avatar;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 角色：0-管理员 1-商家 2-消费者 */
    private Integer role;
    /** 状态：0-禁用 1-正常 */
    private Integer status;
    /** 创建时间 */
    private Date createTime;
    /** 更新时间 */
    private Date updateTime;
    /** Token（非数据库字段，登录时使用） */
    private String token;
}
