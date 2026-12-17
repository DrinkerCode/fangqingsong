package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.Blessing;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface BlessingMapper extends BaseMapper<Blessing> {
    List<Blessing> findByUserId(@Param("userId") Long userId);
    Blessing findTodayBlessing(@Param("userId") Long userId, @Param("today") Date today);

}