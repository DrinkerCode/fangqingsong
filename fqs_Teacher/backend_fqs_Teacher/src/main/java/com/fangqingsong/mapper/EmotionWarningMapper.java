package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.EmotionWarning;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface EmotionWarningMapper extends BaseMapper<EmotionWarning> {
    
    @Select("SELECT DATE(create_time) as date, COUNT(*) as count " +
            "FROM emotion_warning " +
            "WHERE user_id = #{userId} " +
            "AND create_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "GROUP BY DATE(create_time) " +
            "ORDER BY date")
    List<Map<String, Object>> getEmotionTrendByUserId(Long userId);
    
    @Select("SELECT emotion_type, COUNT(*) as count " +
            "FROM emotion_warning " +
            "WHERE user_id = #{userId} " +
            "AND create_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "GROUP BY emotion_type")
    List<Map<String, Object>> getEmotionTypeDistribution(Long userId);
    
    @Select("SELECT warning_level, COUNT(*) as count " +
            "FROM emotion_warning " +
            "WHERE is_processed = 0 " +
            "GROUP BY warning_level")
    List<Map<String, Object>> getUnprocessedWarningStats();
    
    @Select("SELECT " +
            "COUNT(*) as totalCount, " +
            "SUM(CASE WHEN is_processed = 0 THEN 1 ELSE 0 END) as unprocessedCount, " +
            "SUM(CASE WHEN warning_level = 'HIGH' THEN 1 ELSE 0 END) as highLevelCount, " +
            "SUM(CASE WHEN warning_level = 'MEDIUM' THEN 1 ELSE 0 END) as mediumLevelCount, " +
            "SUM(CASE WHEN warning_level = 'LOW' THEN 1 ELSE 0 END) as lowLevelCount " +
            "FROM emotion_warning")
    Map<String, Object> getOverallWarningStats();
    
    @Select("SELECT warning_level as level, COUNT(*) as count " +
            "FROM emotion_warning " +
            "WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
            "GROUP BY warning_level")
    List<Map<String, Object>> getWarningLevelDistribution();
}
