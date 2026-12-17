package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.entity.Teacher;
import com.fangqingsong.service.TeacherService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class TeacherAuthController {
    
    @Resource
    private TeacherService teacherService;
    
    /**
     * 教师登录
     */
    @PostMapping("/teacher/login")
    public Response<?> login(@RequestBody Map<String, String> loginRequest) {
        try {
            String username = loginRequest.get("username");
            String password = loginRequest.get("password");
            
            if (username == null || password == null) {
                return Response.error("用户名和密码不能为空");
            }
            
            Map<String, Object> result = teacherService.login(username, password);
            return Response.success(result);
        } catch (Exception e) {
            return Response.error(e.getMessage());
        }
    }
    
    /**
     * 教师注册
     */
    @PostMapping("/teacher/register")
    public Response<?> register(@RequestBody Teacher teacher) {
        try {
            if (teacher.getUsername() == null || teacher.getPassword() == null) {
                return Response.error("用户名和密码不能为空");
            }
            
            if (teacher.getRealName() == null) {
                return Response.error("真实姓名不能为空");
            }
            
            Teacher registered = teacherService.register(teacher);
            registered.setPassword(null);
            return Response.success(registered);
        } catch (Exception e) {
            return Response.error(e.getMessage());
        }
    }
    
    /**
     * 获取教师信息
     */
    @GetMapping("/teacher/info")
    public Response<?> getTeacherInfo(@RequestParam Long teacherId) {
        try {
            Teacher teacher = teacherService.getTeacherInfo(teacherId);
            if (teacher == null) {
                return Response.error("教师不存在");
            }
            return Response.success(teacher);
        } catch (Exception e) {
            return Response.error(e.getMessage());
        }
    }
}
