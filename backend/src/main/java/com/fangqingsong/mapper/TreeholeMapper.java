package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.Treehole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TreeholeMapper extends BaseMapper<Treehole> {
    List<Treehole> findByUserId(@Param("userId") Long userId);

}