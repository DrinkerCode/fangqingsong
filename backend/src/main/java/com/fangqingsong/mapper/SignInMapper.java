package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.SignIn;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

public interface SignInMapper extends BaseMapper<SignIn> {
    SignIn findTodaySignIn(@Param("userId") Long userId, @Param("today") Date today);
    List<SignIn> findSignInRecords(@Param("userId") Long userId, @Param("startDate") Date startDate, @Param("endDate") Date endDate);

}