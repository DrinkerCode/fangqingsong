package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.Pray;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PrayMapper extends BaseMapper<Pray> {
    List<Pray> findByUserId(@Param("userId") Long userId);

}