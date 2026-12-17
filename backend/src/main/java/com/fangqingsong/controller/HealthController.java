package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.service.HealthService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;


import java.text.SimpleDateFormat;
import java.util.Date;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    @Resource
    private HealthService healthService;

    @PostMapping("/upload")
    public Response<?> uploadHealthData(HttpServletRequest request, @RequestParam String type, @RequestParam Double value, @RequestParam String recordDate) {
        Long userId = (Long) request.getAttribute("userId");
        Date date = null;
        try {
            date = new SimpleDateFormat("yyyy-MM-dd").parse(recordDate);
        } catch (Exception e) {
            return Response.error("日期格式错误");
        }
        return Response.success(healthService.uploadHealthData(userId, type, value, date));
    }

    @GetMapping("/records")
    public Response<?> getHealthRecords(HttpServletRequest request, @RequestParam(required = false) String type, @RequestParam(required = false) String startDate, @RequestParam(required = false) String endDate) {
        Long userId = (Long) request.getAttribute("userId");
        Date start = null;
        Date end = null;
        try {
            if (startDate != null) {
                start = new SimpleDateFormat("yyyy-MM-dd").parse(startDate);
            }
            if (endDate != null) {
                end = new SimpleDateFormat("yyyy-MM-dd").parse(endDate);
            }
        } catch (Exception e) {
            return Response.error("日期格式错误");
        }
        return Response.success(healthService.getHealthRecords(userId, type, start, end));
    }

    @PostMapping("/decode")
    public Response<?> decodeWeRunData(@RequestParam String encryptedData, @RequestParam String iv, @RequestParam String sessionKey) {
        return Response.success(healthService.decodeWeRunData(encryptedData, iv, sessionKey));
    }

}