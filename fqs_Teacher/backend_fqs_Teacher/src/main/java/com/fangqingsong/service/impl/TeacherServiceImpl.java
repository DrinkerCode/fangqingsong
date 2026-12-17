package com.fangqingsong.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fangqingsong.entity.Teacher;
import com.fangqingsong.mapper.TeacherMapper;
import com.fangqingsong.service.TeacherService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class TeacherServiceImpl extends ServiceImpl<TeacherMapper, Teacher> implements TeacherService {
    
    @Override
    public Map<String, Object> login(String username, String password) {
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getUsername, username);
        Teacher teacher = this.getOne(wrapper);
        
        if (teacher == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 简单密码验证（生产环境应使用加密）
        if (!teacher.getPassword().equals(password)) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        if (teacher.getStatus() != null && teacher.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", teacher.getId());
        result.put("username", teacher.getUsername());
        result.put("realName", teacher.getRealName());
        result.put("department", teacher.getDepartment());
        result.put("avatar", teacher.getAvatar());
        
        return result;
    }
    
    @Override
    public Teacher register(Teacher teacher) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<Teacher> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Teacher::getUsername, teacher.getUsername());
        Teacher existing = this.getOne(wrapper);
        
        if (existing != null) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 设置默认值
        teacher.setStatus(1);
        teacher.setCreateTime(new Date());
        teacher.setUpdateTime(new Date());
        
        this.save(teacher);
        return teacher;
    }
    
    @Override
    public Teacher getTeacherInfo(Long teacherId) {
        Teacher teacher = this.getById(teacherId);
        if (teacher != null) {
            teacher.setPassword(null); // 不返回密码
        }
        return teacher;
    }
}
