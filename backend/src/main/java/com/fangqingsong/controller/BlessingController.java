package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.dto.BlessingDTO;
import com.fangqingsong.service.BlessingService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/blessing")
public class BlessingController {

    @Resource
    private BlessingService blessingService;

    @PostMapping("/submit")
    public Response<?> submitBlessing(HttpServletRequest request, @RequestBody BlessingDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        
        System.out.println("===== 收到许愿请求 =====");
        System.out.println("userId: " + userId);
        System.out.println("content: " + dto.getContent());
        
        if (userId == null) {
            System.err.println("✗ 错误：userId 为 null");
            return Response.error("未获取到用户 ID，请重新登录");
        }
        
        return Response.success(blessingService.submitBlessing(userId, dto.getContent()));
    }

    @GetMapping("/today")
    public Response<?> getTodayStatus(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(blessingService.getTodayStatus(userId));
    }

    @GetMapping("/history")
    public Response<?> getHistory(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        System.out.println("===== 收到获取许愿历史请求 =====");
        System.out.println("userId: " + userId);
        System.out.println("Request URI: " + request.getRequestURI());
        System.out.println("Request Method: " + request.getMethod());
        
        if (userId == null) {
            System.err.println("✗ 错误：userId 为 null");
            return Response.error("未获取到用户 ID，请重新登录");
        }
        
        System.out.println("准备调用 blessingService.getBlessings()...");
        var result = blessingService.getBlessings(userId);
        System.out.println("✓ 获取成功，返回数据：" + (result != null ? result.toString() : "null"));
        
        return Response.success(result);
    }

}