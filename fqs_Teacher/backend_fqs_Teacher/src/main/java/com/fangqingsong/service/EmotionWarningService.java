package com.fangqingsong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fangqingsong.entity.EmotionWarning;

import java.util.List;
import java.util.Map;

public interface EmotionWarningService extends IService<EmotionWarning> {
    List<Map<String, Object>> getEmotionTrend(Long userId);
    List<Map<String, Object>> getEmotionTypeDistribution(Long userId);
    List<Map<String, Object>> getUnprocessedWarningStats();
    List<Map<String, Object>> getUserWarnings(Long userId);
    Map<String, Object> getOverallWarningStats();
    List<Map<String, Object>> getWarningLevelDistribution();
}
