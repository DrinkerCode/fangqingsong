package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.Blessing;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface BlessingMapper extends BaseMapper<Blessing> {
    
    @Select("SELECT DATE(create_time) as date, COUNT(*) as count " +
            "FROM blessing " +
            "WHERE user_id = #{userId} " +
            "AND create_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "GROUP BY DATE(create_time) " +
            "ORDER BY date")
    List<Map<String, Object>> getBlessingTrendByUserId(Long userId);
    
    @Select("SELECT " +
            "COUNT(*) as totalCount, " +
            "COUNT(DISTINCT user_id) as activeUsers, " +
            "SUM(CASE WHEN create_time >= DATE_SUB(CURDATE(), INTERVAL 1 DAY) THEN 1 ELSE 0 END) as todayCount, " +
            "SUM(CASE WHEN create_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) THEN 1 ELSE 0 END) as weekCount " +
            "FROM blessing")
    Map<String, Object> getOverallBlessingStats();
    
    @Select("SELECT DATE(create_time) as date, COUNT(*) as count " +
            "FROM blessing " +
            "WHERE create_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
            "GROUP BY DATE(create_time) " +
            "ORDER BY date")
    List<Map<String, Object>> getRecentBlessingTrend();
}
