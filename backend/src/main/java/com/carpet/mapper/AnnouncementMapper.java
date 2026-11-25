package com.carpet.mapper;

import com.carpet.entity.Announcement;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 公告Mapper接口
 */
public interface AnnouncementMapper {
    /** 查询所有有效公告 */
    List<Announcement> findActive();
    /** 根据ID查询 */
    Announcement findById(@Param("id") Long id);
    /** 分页查询 */
    List<Announcement> findPage(@Param("keyword") String keyword,
                                @Param("offset") int offset, @Param("pageSize") int pageSize);
    /** 查询总数 */
    long countTotal(@Param("keyword") String keyword);
    /** 插入 */
    int insert(Announcement announcement);
    /** 更新 */
    int update(Announcement announcement);
    /** 删除 */
    int deleteById(@Param("id") Long id);
}
