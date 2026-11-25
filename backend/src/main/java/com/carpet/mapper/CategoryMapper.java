package com.carpet.mapper;

import com.carpet.entity.Category;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 分类Mapper接口
 */
public interface CategoryMapper {
    /** 查询所有分类 */
    List<Category> findAll();
    /** 根据ID查询 */
    Category findById(@Param("id") Long id);
    /** 插入分类 */
    int insert(Category category);
    /** 更新分类 */
    int update(Category category);
    /** 删除分类 */
    int deleteById(@Param("id") Long id);
    /** 分页查询 */
    List<Category> findPage(@Param("keyword") String keyword,
                            @Param("offset") int offset, @Param("pageSize") int pageSize);
    /** 查询总数 */
    long countTotal(@Param("keyword") String keyword);
}
