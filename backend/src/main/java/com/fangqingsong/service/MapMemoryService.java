package com.fangqingsong.service;

import com.fangqingsong.entity.MapMemory;
import com.fangqingsong.mapper.MapMemoryMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class MapMemoryService {

    @Resource
    private MapMemoryMapper mapMemoryMapper;

    public MapMemory saveMemory(Long userId, Double latitude, Double longitude, String imageUrl, String content) {
        MapMemory memory = new MapMemory();
        memory.setUserId(userId);
        memory.setLatitude(latitude);
        memory.setLongitude(longitude);
        memory.setImageUrl(imageUrl);  // 保存图片 URL
        memory.setContent(content);
        memory.setCreateTime(new Date());
        mapMemoryMapper.insert(memory);
        return memory;
    }

    public List<MapMemory> getMemories(Long userId) {
        System.out.println("[MapMemoryService] 开始获取用户 " + userId + " 的地图记忆...");
        List<MapMemory> result = mapMemoryMapper.findByUserId(userId);
        System.out.println("[MapMemoryService] 获取到 " + (result != null ? result.size() : 0) + " 条记录");
        return result;
    }

}