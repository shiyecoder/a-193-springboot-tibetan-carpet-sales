package com.carpet.mapper;

import com.carpet.entity.Culture;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 文化知识Mapper接口
 */
public interface CultureMapper {
    /** 根据ID查询 */
    Culture findById(@Param("id") Long id);
    /** 分页查询 */
    List<Culture> findPage(@Param("keyword") String keyword, @Param("category") String category,
                           @Param("offset") int offset, @Param("pageSize") int pageSize);
    /** 查询总数 */
    long countTotal(@Param("keyword") String keyword, @Param("category") String category);
    /** 插入 */
    int insert(Culture culture);
    /** 更新 */
    int update(Culture culture);
    /** 删除 */
    int deleteById(@Param("id") Long id);
    /** 查询所有（前台展示） */
    List<Culture> findAll(@Param("category") String category);
}
