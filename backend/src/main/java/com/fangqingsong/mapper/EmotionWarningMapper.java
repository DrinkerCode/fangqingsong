package com.fangqingsong.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 消极情绪警告 Mapper 接口
 */
@Mapper
public interface EmotionWarningMapper {
    
    /**
     * 插入消极情绪警告记录
     * @param params 包含 userId, content, emotionType, warningLevel 等参数
     */
    void insertWarning(@Param("params") Map<String, Object> params);
    
    /**
     * 查询未处理的警告列表
     * @param params 可选的 warningLevel 过滤条件
     * @return 未处理的警告列表
     */
    List<Map<String, Object>> selectUnprocessed(@Param("params") Map<String, Object> params);
    
    /**
     * 根据用户 ID 查询所有警告记录
     * @param userId 用户 ID
     * @return 用户的警告记录列表
     */
    List<Map<String, Object>> selectByUserId(@Param("userId") Long userId);
    
    /**
     * 更新为已处理状态
     * @param params 包含 id 和 remark 参数
     */
    void updateProcessed(@Param("params") Map<String, Object> params);
    
    /**
     * 统计各等级的未处理数量
     * @return 统计结果
     */
    Map<String, Object> countByLevel();
    
    /**
     * 统计总未处理数
     * @return 总数
     */
    int countUnprocessed();
}
