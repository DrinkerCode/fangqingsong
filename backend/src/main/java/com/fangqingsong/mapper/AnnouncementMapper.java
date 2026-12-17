package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.Announcement;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface AnnouncementMapper extends BaseMapper<Announcement> {
    
    /**
     * 查询公告列表（支持类型筛选）
     */
    List<Announcement> findAnnouncements(@Param("type") String type);
}
