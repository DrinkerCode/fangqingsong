package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.PrivateChatApply;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PrivateChatApplyMapper extends BaseMapper<PrivateChatApply> {
    PrivateChatApply findByApplicantAndTarget(@Param("applicantId") Long applicantId, @Param("targetId") Long targetId);
    List<PrivateChatApply> findByTargetId(@Param("targetId") Long targetId, @Param("status") String status);

}