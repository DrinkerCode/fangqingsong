package com.fangqingsong.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fangqingsong.entity.Teacher;

import java.util.Map;

public interface TeacherService extends IService<Teacher> {
    Map<String, Object> login(String username, String password);
    Teacher register(Teacher teacher);
    Teacher getTeacherInfo(Long teacherId);
}
