package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.service.SignInService;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.util.Date;

@RestController
@RequestMapping("/api/sign-in")
public class SignInController {

    @Resource
    private SignInService signInService;

    @PostMapping
    public Response<?> submitSignIn(HttpServletRequest request, @RequestParam String location) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(signInService.submitSignIn(userId, location));
    }

    @GetMapping("/records")
    public Response<?> getSignInRecords(HttpServletRequest request, @RequestParam(required = false) String startDate, @RequestParam(required = false) String endDate) {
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
        return Response.success(signInService.getSignInRecords(userId, start, end));
    }

    @GetMapping("/today")
    public Response<?> getTodayStatus(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        // 返回今日签到状态和累计天数
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("todaySignIn", signInService.getTodayStatus(userId));
        result.put("totalDays", signInService.getTotalSignInDays(userId));
        return Response.success(result);
    }

}