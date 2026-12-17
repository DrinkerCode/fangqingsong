package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.SignIn;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface SignInMapper extends BaseMapper<SignIn> {
    
    @Select("SELECT DATE(sign_time) as date, COUNT(*) as count " +
            "FROM sign_in " +
            "WHERE user_id = #{userId} " +
            "AND sign_time >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
            "GROUP BY DATE(sign_time) " +
            "ORDER BY date")
    List<Map<String, Object>> getAttendanceTrendByUserId(Long userId);
    
    @Select("SELECT COUNT(DISTINCT DATE(sign_time)) as totalDays " +
            "FROM sign_in " +
            "WHERE user_id = #{userId}")
    Integer getTotalAttendanceDays(Long userId);
    
    @Select("SELECT " +
            "COUNT(*) as totalCount, " +
            "COUNT(DISTINCT user_id) as activeUsers, " +
            "SUM(CASE WHEN sign_time >= DATE_SUB(CURDATE(), INTERVAL 1 DAY) THEN 1 ELSE 0 END) as todayCount, " +
            "SUM(CASE WHEN sign_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) THEN 1 ELSE 0 END) as weekCount " +
            "FROM sign_in")
    Map<String, Object> getOverallAttendanceStats();
    
    @Select("SELECT DATE(sign_time) as date, COUNT(*) as count " +
            "FROM sign_in " +
            "WHERE sign_time >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) " +
            "GROUP BY DATE(sign_time) " +
            "ORDER BY date")
    List<Map<String, Object>> getRecentAttendanceTrend();
}
