package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.PrivateChat;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PrivateChatMapper extends BaseMapper<PrivateChat> {
    List<PrivateChat> findBySenderAndReceiver(@Param("senderId") Long senderId, @Param("receiverId") Long receiverId);

}