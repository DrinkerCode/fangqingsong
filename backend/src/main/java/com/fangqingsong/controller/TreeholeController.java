package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.dto.TreeholeRecordDTO;
import com.fangqingsong.service.TreeholeService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
@RestController
@RequestMapping("/api/treehole")
public class TreeholeController {

    @Resource
    private TreeholeService treeholeService;

    @PostMapping("/record")
    public Response<?> saveRecord(HttpServletRequest request, 
                                  @RequestBody(required = false) TreeholeRecordDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        
        System.out.println("===== 收到树洞保存请求 =====");
        System.out.println("Request Content-Type: " + request.getContentType());
        System.out.println("userId: " + userId);
        System.out.println("content: " + (dto != null && dto.getContent() != null ? dto.getContent() : "null"));
        System.out.println("emotionType: " + (dto != null ? dto.getEmotionType() : "null"));
        System.out.println("imageBase64 length: " + (dto != null && dto.getImageBase64() != null ? dto.getImageBase64().length() : 0));
        System.out.println("isNegative: " + (dto != null ? dto.getIsNegative() : "null"));
        
        // 如果 content 为空，使用默认值
        String content = "今日心情...";
        if (dto != null && dto.getContent() != null && !dto.getContent().trim().isEmpty()) {
            content = dto.getContent();
        }
        
        System.out.println("最终 content: " + content);
        System.out.println("准备调用 service 保存...");
        
        try {
            var result = treeholeService.saveRecord(
                userId, 
                content,
                dto != null ? dto.getEmotionType() : null,
                dto != null ? dto.getImageBase64() : null,
                dto != null ? dto.getIsNegative() : null
            );
            System.out.println("✓ 保存成功");
            return Response.success(result);
        } catch (Exception e) {
            System.err.println("✗ 保存失败：" + e.getMessage());
            e.printStackTrace();
            return Response.error("保存失败：" + e.getMessage());
        }
    }

    @GetMapping("/records")
    public Response<?> getHistoryRecords(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(treeholeService.getHistoryRecords(userId));
    }

    @DeleteMapping("/record/{id}")
    public Response<?> deleteRecord(HttpServletRequest request, @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        treeholeService.deleteRecord(id, userId);
        return Response.success(null);
    }

    @PutMapping("/record/{id}")
    public Response<?> updateRecord(HttpServletRequest request, 
                                    @PathVariable Long id,
                                    @RequestBody(required = false) TreeholeRecordDTO dto) {
        Long userId = (Long) request.getAttribute("userId");
        
        System.out.println("===== 收到树洞更新请求 =====");
        System.out.println("recordId: " + id);
        System.out.println("userId: " + userId);
        System.out.println("content: " + (dto != null && dto.getContent() != null ? dto.getContent() : "null"));
        System.out.println("emotionType: " + (dto != null ? dto.getEmotionType() : "null"));
        System.out.println("imageBase64 length: " + (dto != null && dto.getImageBase64() != null ? dto.getImageBase64().length() : 0));
        System.out.println("isNegative: " + (dto != null ? dto.getIsNegative() : "null"));
        
        // 如果 content 为空，使用默认值
        String content = "今日心情...";
        if (dto != null && dto.getContent() != null && !dto.getContent().trim().isEmpty()) {
            content = dto.getContent();
        }
        
        System.out.println("最终 content: " + content);
        System.out.println("准备调用 service 更新...");
        
        try {
            var result = treeholeService.updateRecord(
                id, 
                userId,
                content,
                dto != null ? dto.getEmotionType() : null,
                dto != null ? dto.getImageBase64() : null,
                dto != null ? dto.getIsNegative() : null
            );
            System.out.println("✓ 更新成功");
            return Response.success(result);
        } catch (Exception e) {
            System.err.println("✗ 更新失败：" + e.getMessage());
            e.printStackTrace();
            return Response.error("更新失败：" + e.getMessage());
        }
    }

}