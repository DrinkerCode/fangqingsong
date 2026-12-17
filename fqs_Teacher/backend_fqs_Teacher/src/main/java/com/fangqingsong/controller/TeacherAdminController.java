package com.fangqingsong.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fangqingsong.common.Response;
import com.fangqingsong.entity.Teacher;
import com.fangqingsong.service.TeacherService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/teachers")
public class TeacherAdminController {
    
    @Resource
    private TeacherService teacherService;
    
    /**
     * 获取所有教师列表
     */
    @GetMapping
    public Response<?> getAllTeachers() {
        List<Teacher> teachers = teacherService.list();
        
        // 不返回密码
        List<Teacher> result = teachers.stream().map(teacher -> {
            Teacher t = new Teacher();
            t.setId(teacher.getId());
            t.setUsername(teacher.getUsername());
            t.setRealName(teacher.getRealName());
            t.setPhone(teacher.getPhone());
            t.setEmail(teacher.getEmail());
            t.setDepartment(teacher.getDepartment());
            t.setAvatar(teacher.getAvatar());
            t.setStatus(teacher.getStatus());
            t.setCreateTime(teacher.getCreateTime());
            return t;
        }).collect(Collectors.toList());
        
        return Response.success(result);
    }
    
    /**
     * 获取教师详情
     */
    @GetMapping("/{id}")
    public Response<?> getTeacherDetail(@PathVariable Long id) {
        Teacher teacher = teacherService.getById(id);
        if (teacher == null) {
            return Response.error("教师不存在");
        }
        teacher.setPassword(null);
        return Response.success(teacher);
    }
    
    /**
     * 更新教师信息
     */
    @PutMapping("/{id}")
    public Response<?> updateTeacher(@PathVariable Long id, @RequestBody Teacher teacher) {
        Teacher existing = teacherService.getById(id);
        if (existing == null) {
            return Response.error("教师不存在");
        }
        
        teacher.setId(id);
        teacher.setPassword(null); // 不允许通过此接口修改密码
        teacherService.updateById(teacher);
        
        return Response.success(null);
    }
    
    /**
     * 禁用/启用教师账号
     */
    @PutMapping("/{id}/status")
    public Response<?> updateTeacherStatus(@PathVariable Long id, @RequestParam Integer status) {
        Teacher teacher = teacherService.getById(id);
        if (teacher == null) {
            return Response.error("教师不存在");
        }
        
        teacher.setStatus(status);
        teacherService.updateById(teacher);
        
        return Response.success(null);
    }
    
    /**
     * 删除教师
     */
    @DeleteMapping("/{id}")
    public Response<?> deleteTeacher(@PathVariable Long id) {
        Teacher teacher = teacherService.getById(id);
        if (teacher == null) {
            return Response.error("教师不存在");
        }
        
        teacherService.removeById(id);
        return Response.success(null);
    }
}
