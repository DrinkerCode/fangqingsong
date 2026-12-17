package com.fangqingsong.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fangqingsong.common.Response;
import com.fangqingsong.entity.Announcement;
import com.fangqingsong.service.AnnouncementService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 公告控制器
 */
@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    @Resource
    private AnnouncementService announcementService;

    /**
     * 获取公告列表（支持类型筛选）
     */
    @GetMapping
    public Response<?> getAnnouncements(@RequestParam(required = false) String type) {
        List<Announcement> announcements = announcementService.getAnnouncements(type);
        return Response.success(announcements);
    }

    /**
     * 获取公告详情
     */
    @GetMapping("/{id}")
    public Response<?> getAnnouncement(@PathVariable Long id) {
        Announcement announcement = announcementService.getById(id);
        if (announcement == null) {
            return Response.error(404, "公告不存在");
        }
        return Response.success(announcement);
    }

    /**
     * 发布公告（管理员）- TODO: 需要添加权限验证
     */
    @PostMapping
    public Response<?> createAnnouncement(@RequestBody Announcement announcement) {
        announcementService.save(announcement);
        return Response.success(announcement.getId());
    }

    /**
     * 更新公告（管理员）- TODO: 需要添加权限验证
     */
    @PutMapping("/{id}")
    public Response<?> updateAnnouncement(@PathVariable Long id, @RequestBody Announcement announcement) {
        announcement.setId(id);
        announcementService.updateById(announcement);
        return Response.success(null);
    }

    /**
     * 删除公告（管理员）- TODO: 需要添加权限验证
     */
    @DeleteMapping("/{id}")
    public Response<?> deleteAnnouncement(@PathVariable Long id) {
        announcementService.removeById(id);
        return Response.success(null);
    }
}
