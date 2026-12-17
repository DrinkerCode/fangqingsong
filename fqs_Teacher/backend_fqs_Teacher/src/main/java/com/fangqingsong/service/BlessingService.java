package com.fangqingsong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fangqingsong.entity.Blessing;

import java.util.List;
import java.util.Map;

public interface BlessingService extends IService<Blessing> {
    List<Map<String, Object>> getBlessingTrend(Long userId);
    List<Map<String, Object>> getUserBlessings(Long userId);
    Map<String, Object> getOverallBlessingStats();
    List<Map<String, Object>> getRecentBlessingTrend();
}
