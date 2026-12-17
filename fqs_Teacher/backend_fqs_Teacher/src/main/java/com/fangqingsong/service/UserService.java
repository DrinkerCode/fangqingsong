package com.fangqingsong.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.fangqingsong.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {
    IPage<Map<String, Object>> getStudentsByPage(Integer pageNum, Integer pageSize);
    Map<String, Object> getStudentDetail(Long userId);
}
