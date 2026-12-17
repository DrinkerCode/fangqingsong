package com.fangqingsong.service;

import com.fangqingsong.entity.Blessing;
import com.fangqingsong.mapper.BlessingMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;


import java.util.Date;
import java.util.List;

@Service
public class BlessingService {

    @Resource
    private BlessingMapper blessingMapper;

    public Blessing submitBlessing(Long userId, String content) {
        Blessing blessing = new Blessing();
        blessing.setUserId(userId);
        blessing.setContent(content);
        blessing.setCreateTime(new Date());
        blessingMapper.insert(blessing);
        return blessing;
    }

    public List<Blessing> getBlessings(Long userId) {
        System.out.println("[BlessingService] 开始获取用户 " + userId + " 的许愿历史...");
        List<Blessing> result = blessingMapper.findByUserId(userId);
        System.out.println("[BlessingService] 获取到 " + (result != null ? result.size() : 0) + " 条记录");
        return result;
    }

    public Blessing getTodayStatus(Long userId) {
        Date today = new Date();
        today.setHours(0);
        today.setMinutes(0);
        today.setSeconds(0);
        return blessingMapper.findTodayBlessing(userId, today);
    }

}