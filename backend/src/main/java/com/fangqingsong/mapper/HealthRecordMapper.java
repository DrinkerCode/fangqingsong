package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.HealthRecord;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface HealthRecordMapper extends BaseMapper<HealthRecord> {
    List<HealthRecord> findByUserIdAndType(@Param("userId") Long userId, @Param("type") String type, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

}