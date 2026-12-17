package com.fangqingsong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fangqingsong.entity.SignIn;

import java.util.List;
import java.util.Map;

public interface SignInService extends IService<SignIn> {
    List<Map<String, Object>> getAttendanceTrend(Long userId);
    Integer getTotalAttendanceDays(Long userId);
    List<Map<String, Object>> getUserAttendanceRecords(Long userId);
    Map<String, Object> getOverallAttendanceStats();
    List<Map<String, Object>> getRecentAttendanceTrend();
}
