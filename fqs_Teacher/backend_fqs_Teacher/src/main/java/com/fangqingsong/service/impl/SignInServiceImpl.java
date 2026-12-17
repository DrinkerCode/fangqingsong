package com.fangqingsong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fangqingsong.entity.SignIn;
import com.fangqingsong.mapper.SignInMapper;
import com.fangqingsong.service.SignInService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SignInServiceImpl extends ServiceImpl<SignInMapper, SignIn> implements SignInService {
    
    @Override
    public List<Map<String, Object>> getAttendanceTrend(Long userId) {
        return this.getBaseMapper().getAttendanceTrendByUserId(userId);
    }
    
    @Override
    public Integer getTotalAttendanceDays(Long userId) {
        return this.getBaseMapper().getTotalAttendanceDays(userId);
    }
    
    @Override
    public List<Map<String, Object>> getUserAttendanceRecords(Long userId) {
        LambdaQueryWrapper<SignIn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SignIn::getUserId, userId)
               .orderByDesc(SignIn::getSignTime);
        List<SignIn> records = this.list(wrapper);
        
        return records.stream().map(record -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", record.getId());
            map.put("signTime", record.getSignTime());
            map.put("location", record.getLocation());
            return map;
        }).collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getOverallAttendanceStats() {
        return this.getBaseMapper().getOverallAttendanceStats();
    }
    
    @Override
    public List<Map<String, Object>> getRecentAttendanceTrend() {
        return this.getBaseMapper().getRecentAttendanceTrend();
    }
}
