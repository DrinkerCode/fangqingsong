package com.fangqingsong.service.impl;

import com.fangqingsong.mapper.EmotionWarningMapper;
import com.fangqingsong.service.EmotionWarningService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 消极情绪警告服务实现类
 */
@Service
public class EmotionWarningServiceImpl implements EmotionWarningService {

    @Resource
    private EmotionWarningMapper emotionWarningMapper;

    @Override
    @Transactional
    public Long submitWarning(Long userId, String content, String emotionType, String warningLevel) {
        Map<String, Object> params = new HashMap<>();
        params.put("userId", userId);
        params.put("content", content);
        params.put("emotionType", emotionType);
        params.put("warningLevel", warningLevel);
        
        System.out.println("===== 开始保存情绪警告 =====");
        System.out.println("userId: " + userId);
        System.out.println("content: " + content);
        System.out.println("emotionType: " + emotionType);
        System.out.println("warningLevel: " + warningLevel);
        
        emotionWarningMapper.insertWarning(params);
        
        // 从 params 中获取生成的 ID，需要转换 BigInteger 为 Long
        Object idObj = params.get("id");
        if (idObj != null) {
            if (idObj instanceof Number) {
                System.out.println("✓ 情绪警告记录已保存，ID: " + ((Number) idObj).longValue());
                return ((Number) idObj).longValue();
            }
            return Long.parseLong(idObj.toString());
        }
        System.out.println("✗ 情绪警告记录保存失败，未生成 ID");
        return null;
    }

    @Override
    public List<Map<String, Object>> getUnprocessedWarnings(String warningLevel) {
        Map<String, Object> params = new HashMap<>();
        params.put("warningLevel", warningLevel);
        return emotionWarningMapper.selectUnprocessed(params);
    }

    @Override
    public List<Map<String, Object>> getUserWarnings(Long userId) {
        return emotionWarningMapper.selectByUserId(userId);
    }

    @Override
    @Transactional
    public void processWarning(Long id, String remark) {
        Map<String, Object> params = new HashMap<>();
        params.put("id", id);
        params.put("remark", remark);
        emotionWarningMapper.updateProcessed(params);
    }

    @Override
    public Map<String, Object> getWarningStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // 统计各等级未处理数量
        Map<String, Object> levelCounts = emotionWarningMapper.countByLevel();
        stats.put("levelCounts", levelCounts);
        
        // 总未处理数
        int total = emotionWarningMapper.countUnprocessed();
        stats.put("total", total);
        
        return stats;
    }
}
