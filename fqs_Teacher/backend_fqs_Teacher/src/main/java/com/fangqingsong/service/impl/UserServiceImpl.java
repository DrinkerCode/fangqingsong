package com.fangqingsong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fangqingsong.entity.User;
import com.fangqingsong.mapper.UserMapper;
import com.fangqingsong.service.UserService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    @Override
    public IPage<Map<String, Object>> getStudentsByPage(Integer pageNum, Integer pageSize) {
        // Default values
        if (pageNum == null || pageNum < 1) pageNum = 1;
        if (pageSize == null || pageSize < 1) pageSize = 10;
        
        // Create pagination page
        Page<User> page = new Page<>(pageNum, pageSize);
        
        // Query with pagination
        IPage<User> userPage = this.page(page, new LambdaQueryWrapper<User>().orderByDesc(User::getCreateTime));
        
        // Convert to Map format
        List<Map<String, Object>> records = userPage.getRecords().stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", user.getId());
            map.put("username", user.getUsername());
            map.put("realName", user.getRealName());
            map.put("phone", user.getPhone());
            map.put("avatar", user.getAvatar());
            map.put("createTime", user.getCreateTime());
            return map;
        }).collect(Collectors.toList());
        
        // Create result page with converted records
        Page<Map<String, Object>> resultPage = new Page<>(pageNum, pageSize, userPage.getTotal());
        resultPage.setRecords(records);
        
        return resultPage;
    }
    
    @Override
    public Map<String, Object> getStudentDetail(Long userId) {
        User user = this.getById(userId);
        if (user == null) {
            return null;
        }
        
        Map<String, Object> detail = new HashMap<>();
        detail.put("id", user.getId());
        detail.put("username", user.getUsername());
        detail.put("realName", user.getRealName());
        detail.put("phone", user.getPhone());
        detail.put("avatar", user.getAvatar());
        detail.put("birthday", user.getBirthday());
        detail.put("createTime", user.getCreateTime());
        
        return detail;
    }
}
