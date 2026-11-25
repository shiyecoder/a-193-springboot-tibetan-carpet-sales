package com.carpet.service.impl;

import com.carpet.common.PageResult;
import com.carpet.common.Result;
import com.carpet.entity.Announcement;
import com.carpet.mapper.AnnouncementMapper;
import com.carpet.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 公告服务实现类
 */
@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Override
    public Result<List<Announcement>> getActiveAnnouncements() {
        return Result.success(announcementMapper.findActive());
    }

    @Override
    public Result<PageResult<Announcement>> getAnnouncementPage(String keyword, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Announcement> list = announcementMapper.findPage(keyword, offset, pageSize);
        long total = announcementMapper.countTotal(keyword);
        return Result.success(new PageResult<>(total, list, pageNum, pageSize));
    }

    @Override
    public Result<?> addAnnouncement(Announcement announcement) {
        if (announcement.getStatus() == null) announcement.setStatus(1);
        announcementMapper.insert(announcement);
        return Result.success("公告添加成功");
    }

    @Override
    public Result<?> updateAnnouncement(Announcement announcement) {
        announcementMapper.update(announcement);
        return Result.success("公告更新成功");
    }

    @Override
    public Result<?> deleteAnnouncement(Long id) {
        announcementMapper.deleteById(id);
        return Result.success("公告删除成功");
    }
}
