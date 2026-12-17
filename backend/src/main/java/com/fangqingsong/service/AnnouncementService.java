package com.fangqingsong.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fangqingsong.entity.Announcement;
import com.fangqingsong.mapper.AnnouncementMapper;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AnnouncementService extends ServiceImpl<AnnouncementMapper, Announcement> {
    
    /**
     * 查询公告列表（支持类型筛选）
     */
    public List<Announcement> getAnnouncements(String type) {
        return baseMapper.findAnnouncements(type);
    }
}
