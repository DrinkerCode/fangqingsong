package com.fangqingsong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fangqingsong.entity.Blessing;
import com.fangqingsong.mapper.BlessingMapper;
import com.fangqingsong.service.BlessingService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BlessingServiceImpl extends ServiceImpl<BlessingMapper, Blessing> implements BlessingService {
    
    @Override
    public List<Map<String, Object>> getBlessingTrend(Long userId) {
        return this.getBaseMapper().getBlessingTrendByUserId(userId);
    }
    
    @Override
    public List<Map<String, Object>> getUserBlessings(Long userId) {
        LambdaQueryWrapper<Blessing> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Blessing::getUserId, userId)
               .orderByDesc(Blessing::getCreateTime);
        List<Blessing> blessings = this.list(wrapper);
        
        return blessings.stream().map(blessing -> {
            Map<String, Object> map = new java.util.HashMap<>();
            map.put("id", blessing.getId());
            map.put("content", blessing.getContent());
            map.put("createTime", blessing.getCreateTime());
            return map;
        }).collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getOverallBlessingStats() {
        return this.getBaseMapper().getOverallBlessingStats();
    }
    
    @Override
    public List<Map<String, Object>> getRecentBlessingTrend() {
        return this.getBaseMapper().getRecentBlessingTrend();
    }
}
