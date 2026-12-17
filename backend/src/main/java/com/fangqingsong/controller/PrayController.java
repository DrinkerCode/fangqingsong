package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.service.PrayService;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
@RestController
@RequestMapping("/api/pray")
public class PrayController {

    @Resource
    private PrayService prayService;

    @PostMapping("/create")
    public Response<?> createPrayRecord(HttpServletRequest request, @RequestParam String content) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(prayService.createPrayRecord(userId, content));
    }

    @GetMapping("/records")
    public Response<?> getPrayRecords(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(prayService.getPrayRecords(userId));
    }

    @PostMapping("/draw-fortune")
    public Response<?> drawFortune(HttpServletRequest request, @RequestParam String type) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(prayService.drawFortune(userId, type));
    }

}