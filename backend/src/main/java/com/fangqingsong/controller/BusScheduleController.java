package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 班车时刻控制器（临时实现）
 */
@RestController
@RequestMapping("/api/bus-schedules")
public class BusScheduleController {

    /**
     * 获取班车时刻表
     */
    @GetMapping
    public Response<?> getBusSchedules() {
        // 临时模拟数据
        List<Map<String, Object>> schedules = new ArrayList<>();
        
        Map<String, Object> schedule1 = new HashMap<>();
        schedule1.put("id", 1);
        schedule1.put("routeName", "校本部 - 三江学院");
        schedule1.put("departureTime", "07:30");
        schedule1.put("arrivalTime", "08:00");
        schedule1.put("type", "上班车");
        schedule1.put("status", "normal"); // normal-正常，delay-晚点，cancel-取消
        schedules.add(schedule1);
        
        Map<String, Object> schedule2 = new HashMap<>();
        schedule2.put("id", 2);
        schedule2.put("routeName", "校本部 - 三江学院");
        schedule2.put("departureTime", "12:00");
        schedule2.put("arrivalTime", "12:30");
        schedule2.put("type", "午班车");
        schedule2.put("status", "normal");
        schedules.add(schedule2);
        
        Map<String, Object> schedule3 = new HashMap<>();
        schedule3.put("id", 3);
        schedule3.put("routeName", "三江学院 - 校本部");
        schedule3.put("departureTime", "17:00");
        schedule3.put("arrivalTime", "17:30");
        schedule3.put("type", "下班车");
        schedule3.put("status", "normal");
        schedules.add(schedule3);
        
        return Response.success(schedules);
    }

    /**
     * 创建班车时刻（管理员）
     */
    @PostMapping
    public Response<?> createBusSchedule(@RequestBody Map<String, Object> schedule) {
        // TODO: 实现创建班车逻辑
        return Response.success(null);
    }

    /**
     * 更新班车时刻（管理员）
     */
    @PutMapping("/{id}")
    public Response<?> updateBusSchedule(@PathVariable Long id, @RequestBody Map<String, Object> schedule) {
        // TODO: 实现更新班车逻辑
        return Response.success(null);
    }
}
