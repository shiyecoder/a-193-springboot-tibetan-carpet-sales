package com.carpet.mapper;

import com.carpet.entity.User;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 用户Mapper接口
 */
public interface UserMapper {
    /** 根据用户名查询 */
    User findByUsername(@Param("username") String username);
    /** 根据ID查询 */
    User findById(@Param("id") Long id);
    /** 插入用户 */
    int insert(User user);
    /** 更新用户信息 */
    int update(User user);
    /** 分页查询用户列表 */
    List<User> findPage(@Param("keyword") String keyword, @Param("role") Integer role,
                        @Param("offset") int offset, @Param("pageSize") int pageSize);
    /** 查询用户总数 */
    long countTotal(@Param("keyword") String keyword, @Param("role") Integer role);
    /** 更新状态 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    /** 统计各角色用户数 */
    List<Map<String, Object>> countByRole();
    /** 统计最近days天每天新增用户数 */
    List<Map<String, Object>> countRecentUsers(@Param("days") int days);
    /** 统计某商家累计下单用户数（去重） */
    long countMerchantBuyers(@Param("merchantId") Long merchantId);
}
