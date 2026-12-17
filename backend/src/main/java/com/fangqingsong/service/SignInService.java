package com.fangqingsong.service;

import com.fangqingsong.entity.SignIn;
import com.fangqingsong.mapper.SignInMapper;
import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class SignInService {

    @Resource
    private SignInMapper signInMapper;

    public SignIn submitSignIn(Long userId, String location) {
        SignIn signIn = new SignIn();
        signIn.setUserId(userId);
        signIn.setSignTime(new Date());
        signIn.setLocation(location);
        signInMapper.insert(signIn);
        return signIn;
    }

    public List<SignIn> getSignInRecords(Long userId, Date startDate, Date endDate) {
        return signInMapper.findSignInRecords(userId, startDate, endDate);
    }

    public SignIn getTodayStatus(Long userId) {
        Date today = new Date();
        today.setHours(0);
        today.setMinutes(0);
        today.setSeconds(0);
        return signInMapper.findTodaySignIn(userId, today);
    }
    
    /**
     * 获取累计签到天数
     */
    public int getTotalSignInDays(Long userId) {
        List<SignIn> records = signInMapper.findSignInRecords(userId, null, null);
        return records != null ? records.size() : 0;
    }

}