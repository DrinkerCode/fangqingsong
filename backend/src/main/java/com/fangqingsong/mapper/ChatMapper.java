package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.Chat;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ChatMapper extends BaseMapper<Chat> {
    List<Chat> findByUserId(@Param("userId") Long userId);

}