package com.carpet.controller;

import com.carpet.common.Result;
import com.carpet.entity.Announcement;
import com.carpet.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 公告控制器
 */
@RestController
@RequestMapping("/api/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    /** 公告列表（同时支持前台和后台） */
    @GetMapping("/list")
    public Result<?> getAnnouncementList(@RequestParam(defaultValue = "") String keyword,
                                          @RequestParam(defaultValue = "1") int pageNum,
                                          @RequestParam(defaultValue = "10") int pageSize) {
        return announcementService.getAnnouncementPage(keyword, pageNum, pageSize);
    }

    /** 添加公告 */
    @PostMapping("/add")
    public Result<?> addAnnouncement(@RequestBody Announcement announcement) {
        return announcementService.addAnnouncement(announcement);
    }

    /** 更新公告 */
    @PutMapping("/update")
    public Result<?> updateAnnouncement(@RequestBody Announcement announcement) {
        return announcementService.updateAnnouncement(announcement);
    }

    /** 删除公告 */
    @DeleteMapping("/{id}")
    public Result<?> deleteAnnouncement(@PathVariable Long id) {
        return announcementService.deleteAnnouncement(id);
    }
}
