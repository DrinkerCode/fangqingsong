package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.service.EmotionWarningService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

/**
 * 消极情绪警告控制器
 * 用于接收和查询用户的消极情绪记录
 */
@RestController
@RequestMapping("/api/emotion-warning")
public class EmotionWarningController {

    @Resource
    private EmotionWarningService emotionWarningService;

    /**
     * 提交消极情绪警告
     * 当检测到用户有消极情绪时调用
     */
    @PostMapping
    public Response<?> submitEmotionWarning(
            HttpServletRequest request,
            @RequestParam String content,
            @RequestParam String emotionType,
            @RequestParam(required = false, defaultValue = "medium") String warningLevel) {
        
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(emotionWarningService.submitWarning(userId, content, emotionType, warningLevel));
    }

    /**
     * 获取未处理的消极情绪警告列表
     * 供心理咨询师或管理员查看
     */
    @GetMapping("/unprocessed")
    public Response<?> getUnprocessedWarnings(
            @RequestParam(required = false) String warningLevel) {
        return Response.success(emotionWarningService.getUnprocessedWarnings(warningLevel));
    }

    /**
     * 获取某个用户的所有消极情绪记录
     */
    @GetMapping("/user/{userId}")
    public Response<?> getUserWarnings(@PathVariable Long userId) {
        return Response.success(emotionWarningService.getUserWarnings(userId));
    }

    /**
     * 标记为已处理
     */
    @PostMapping("/{id}/process")
    public Response<?> processWarning(
            @PathVariable Long id,
            @RequestParam(required = false) String remark) {
        emotionWarningService.processWarning(id, remark);
        return Response.success(null);
    }

    /**
     * 统计未处理的警告数量
     */
    @GetMapping("/stats")
    public Response<?> getWarningStats() {
        return Response.success(emotionWarningService.getWarningStats());
    }
}
