package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.service.UserService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/students")
public class StudentController {
    
    @Resource
    private UserService userService;
    
    @GetMapping
    public Response<?> getAllStudents(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        var page = userService.getStudentsByPage(pageNum, pageSize);
        return Response.success(page);
    }
    
    @GetMapping("/{userId}")
    public Response<?> getStudentDetail(@PathVariable Long userId) {
        Map<String, Object> detail = userService.getStudentDetail(userId);
        if (detail == null) {
            return Response.error("学生不存在");
        }
        return Response.success(detail);
    }
}
