package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.MapMemory;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MapMemoryMapper extends BaseMapper<MapMemory> {
    List<MapMemory> findByUserId(@Param("userId") Long userId);

}