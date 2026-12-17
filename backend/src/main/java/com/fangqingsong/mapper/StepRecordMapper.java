package com.fangqingsong.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface StepRecordMapper {

    /**
     * 查询用户的步数记录列表
     */
    @Select("SELECT * FROM step_record WHERE user_id = #{userId} AND record_date = #{date}")
    List<Map<String, Object>> getStepRecordsByDate(@Param("userId") Long userId, @Param("date") String date);

    /**
     * 查询指定日期范围的步数记录
     */
    @Select("SELECT * FROM step_record WHERE user_id = #{userId} AND record_date BETWEEN #{startDate} AND #{endDate} ORDER BY record_date")
    List<Map<String, Object>> getStepRecordsByDateRange(@Param("userId") Long userId, 
                                                         @Param("startDate") String startDate, 
                                                         @Param("endDate") String endDate);

    /**
     * 插入或更新步数记录（使用 REPLACE INTO 处理唯一键冲突）
     */
    @Insert("REPLACE INTO step_record (user_id, steps, record_date, create_time) VALUES (#{userId}, #{steps}, #{recordDate}, NOW())")
    int saveStepRecord(@Param("userId") Long userId, 
                       @Param("steps") int steps, 
                       @Param("recordDate") String recordDate);

    /**
     * 查询用户最新的一条步数记录
     */
    @Select("SELECT * FROM step_record WHERE user_id = #{userId} ORDER BY record_date DESC LIMIT 1")
    Map<String, Object> getLatestStepRecord(@Param("userId") Long userId);
}
