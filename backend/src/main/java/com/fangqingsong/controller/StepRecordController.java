package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.mapper.StepRecordMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 步数记录控制器
 */
@RestController
@RequestMapping("/api/step-records")
public class StepRecordController {

    @Resource
    private StepRecordMapper stepRecordMapper;

    /**
     * 获取步数记录列表
     */
    @GetMapping
    public Response<?> getStepRecords(HttpServletRequest request,
                                      @RequestParam(required = false) String date) {
        Long userId = (Long) request.getAttribute("userId");
        
        List<Map<String, Object>> records;
        
        if (date != null && !date.isEmpty()) {
            // 查询指定日期的步数
            records = stepRecordMapper.getStepRecordsByDate(userId, date);
            System.out.println("=== 查询日期：" + date + " ===");
            System.out.println("=== 用户 ID: " + userId + " ===");
            System.out.println("=== 结果数量：" + records.size() + " ===");
        } else {
            // 查询最近 7 天的步数
            java.time.LocalDate endDate = java.time.LocalDate.now();
            java.time.LocalDate startDate = endDate.minusDays(6);
            System.out.println("=== 查询范围：" + startDate + " 到 " + endDate + " ===");
            System.out.println("=== 用户 ID: " + userId + " ===");
            records = stepRecordMapper.getStepRecordsByDateRange(userId, startDate.toString(), endDate.toString());
            System.out.println("=== 结果数量：" + records.size() + " ===");
            
            // 打印结果详情
            for (Map<String, Object> record : records) {
                System.out.println("记录：" + record);
            }
        }
        
        return Response.success(records);
    }

    /**
     * 获取指定日期范围的步数记录
     */
    @GetMapping("/range")
    public Response<?> getStepRecordsByDateRange(HttpServletRequest request,
                                                  @RequestParam String startDate,
                                                  @RequestParam String endDate) {
        Long userId = (Long) request.getAttribute("userId");
        
        System.out.println("=== /range 接口调用 ===");
        System.out.println("=== 用户 ID: " + userId + " ===");
        System.out.println("=== 查询范围：" + startDate + " 到 " + endDate + " ===");
        
        // 从数据库查询真实数据
        List<Map<String, Object>> records = stepRecordMapper.getStepRecordsByDateRange(userId, startDate, endDate);
        
        System.out.println("=== 结果数量：" + records.size() + " ===");
        for (Map<String, Object> record : records) {
            System.out.println("记录：" + record);
        }
        
        return Response.success(records);
    }

    /**
     * 上传步数记录
     */
    @PostMapping
    public Response<?> uploadStepRecord(HttpServletRequest request,
                                        @RequestBody Map<String, Object> data) {
        Long userId = (Long) request.getAttribute("userId");
        
        try {
            // 提取数据
            Integer steps = (Integer) data.get("steps");
            String recordDate = (String) data.get("recordDate");
            
            if (steps == null || recordDate == null) {
                return Response.error("参数错误");
            }
            
            // 保存到数据库
            stepRecordMapper.saveStepRecord(userId, steps, recordDate);
            
            return Response.success(null);
        } catch (Exception e) {
            return Response.error("保存失败：" + e.getMessage());
        }
    }
}
