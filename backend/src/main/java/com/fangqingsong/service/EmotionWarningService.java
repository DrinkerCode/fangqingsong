package com.fangqingsong.service;

import java.util.List;
import java.util.Map;

/**
 * 消极情绪警告服务接口
 */
public interface EmotionWarningService {
    
    /**
     * 提交消极情绪警告
     * @param userId 用户 ID
     * @param content 情绪内容
     * @param emotionType 情绪类型
     * @param warningLevel 警告级别（low, medium, high）
     * @return 警告记录 ID
     */
    Long submitWarning(Long userId, String content, String emotionType, String warningLevel);
    
    /**
     * 获取未处理的警告列表
     * @param warningLevel 可选的警告级别过滤
     * @return 未处理的警告列表
     */
    List<Map<String, Object>> getUnprocessedWarnings(String warningLevel);
    
    /**
     * 获取某个用户的所有警告记录
     * @param userId 用户 ID
     * @return 用户的警告记录列表
     */
    List<Map<String, Object>> getUserWarnings(Long userId);
    
    /**
     * 标记为已处理
     * @param id 警告记录 ID
     * @param remark 处理备注
     */
    void processWarning(Long id, String remark);
    
    /**
     * 获取警告统计信息
     * @return 统计信息
     */
    Map<String, Object> getWarningStats();
}
