package com.fangqingsong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fangqingsong.entity.EmotionWarning;
import com.fangqingsong.mapper.EmotionWarningMapper;
import com.fangqingsong.service.EmotionWarningService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EmotionWarningServiceImpl extends ServiceImpl<EmotionWarningMapper, EmotionWarning> implements EmotionWarningService {
    
    @Override
    public List<Map<String, Object>> getEmotionTrend(Long userId) {
        return this.getBaseMapper().getEmotionTrendByUserId(userId);
    }
    
    @Override
    public List<Map<String, Object>> getEmotionTypeDistribution(Long userId) {
        return this.getBaseMapper().getEmotionTypeDistribution(userId);
    }
    
    @Override
    public List<Map<String, Object>> getUnprocessedWarningStats() {
        return this.getBaseMapper().getUnprocessedWarningStats();
    }
    
    @Override
    public List<Map<String, Object>> getUserWarnings(Long userId) {
        LambdaQueryWrapper<EmotionWarning> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EmotionWarning::getUserId, userId)
               .orderByDesc(EmotionWarning::getCreateTime);
        List<EmotionWarning> warnings = this.list(wrapper);
        
        return warnings.stream().map(warning -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", warning.getId());
            map.put("content", warning.getContent());
            map.put("emotionType", warning.getEmotionType());
            map.put("warningLevel", warning.getWarningLevel());
            map.put("isProcessed", warning.getIsProcessed());
            map.put("createTime", warning.getCreateTime());
            map.put("processTime", warning.getProcessTime());
            return map;
        }).collect(java.util.stream.Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getOverallWarningStats() {
        return this.getBaseMapper().getOverallWarningStats();
    }
    
    @Override
    public List<Map<String, Object>> getWarningLevelDistribution() {
        return this.getBaseMapper().getWarningLevelDistribution();
    }
}
