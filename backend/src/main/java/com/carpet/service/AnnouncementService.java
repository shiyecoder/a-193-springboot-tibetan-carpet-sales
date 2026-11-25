package com.carpet.service;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.Announcement;
import java.util.List;

/**
 * 公告服务接口
 */
public interface AnnouncementService {
    /** 获取有效公告列表 */
    Result<List<Announcement>> getActiveAnnouncements();
    /** 分页查询 */
    Result<PageResult<Announcement>> getAnnouncementPage(String keyword, int pageNum, int pageSize);
    /** 添加 */
    Result<?> addAnnouncement(Announcement announcement);
    /** 更新 */
    Result<?> updateAnnouncement(Announcement announcement);
    /** 删除 */
    Result<?> deleteAnnouncement(Long id);
}
