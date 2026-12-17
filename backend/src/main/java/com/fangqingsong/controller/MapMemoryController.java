package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.dto.MapMemoryDTO;
import com.fangqingsong.service.MapMemoryService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/map-memory")
public class MapMemoryController {

    @Resource
    private MapMemoryService mapMemoryService;

    @PostMapping
    public Response<?> saveMemory(HttpServletRequest request, @RequestBody MapMemoryDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        
        System.out.println("===== 收到地图记忆发布请求 =====");
        System.out.println("Request Content-Type: " + request.getContentType());
        System.out.println("userId: " + userId);
        System.out.println("latitude: " + dto.getLatitude());
        System.out.println("longitude: " + dto.getLongitude());
        System.out.println("imageUrl: " + dto.getImageUrl());
        System.out.println("content: " + dto.getContent());
        
        if (userId == null) {
            System.err.println("✗ 错误：userId 为 null，无法保存！");
            return Response.error("未获取到用户 ID，请重新登录");
        }
        
        return Response.success(mapMemoryService.saveMemory(
            userId, 
            dto.getLatitude(), 
            dto.getLongitude(), 
            dto.getImageUrl(), 
            dto.getContent()
        ));
    }

    @GetMapping
    public Response<?> getMemories(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        
        System.out.println("===== 收到获取地图记忆请求 =====");
        System.out.println("Request URI: " + request.getRequestURI());
        System.out.println("Request Method: " + request.getMethod());
        System.out.println("userId: " + userId);
        
        if (userId == null) {
            System.err.println("✗ 错误：userId 为 null");
            return Response.error("未获取到用户 ID，请重新登录");
        }
        
        System.out.println("准备调用 mapMemoryService.getMemories()...");
        var result = mapMemoryService.getMemories(userId);
        System.out.println("✓ 获取成功，返回数据：" + (result != null ? result.toString() : "null"));
        
        return Response.success(result);
    }

}