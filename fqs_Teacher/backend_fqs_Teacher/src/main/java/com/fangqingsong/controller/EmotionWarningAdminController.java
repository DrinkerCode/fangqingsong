package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.service.EmotionWarningService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/emotion")
public class EmotionWarningAdminController {
    
    @Resource
    private EmotionWarningService emotionWarningService;
    
    @GetMapping("/trend/{userId}")
    public Response<?> getEmotionTrend(@PathVariable Long userId) {
        List<Map<String, Object>> trend = emotionWarningService.getEmotionTrend(userId);
        return Response.success(trend);
    }
    
    @GetMapping("/distribution/{userId}")
    public Response<?> getEmotionTypeDistribution(@PathVariable Long userId) {
        List<Map<String, Object>> distribution = emotionWarningService.getEmotionTypeDistribution(userId);
        return Response.success(distribution);
    }
    
    @GetMapping("/warnings/{userId}")
    public Response<?> getUserWarnings(@PathVariable Long userId) {
        List<Map<String, Object>> warnings = emotionWarningService.getUserWarnings(userId);
        return Response.success(warnings);
    }
    
    @GetMapping("/stats/unprocessed")
    public Response<?> getUnprocessedWarningStats() {
        List<Map<String, Object>> stats = emotionWarningService.getUnprocessedWarningStats();
        return Response.success(stats);
    }
    
    @GetMapping("/stats/overall")
    public Response<?> getOverallWarningStats() {
        Map<String, Object> stats = emotionWarningService.getOverallWarningStats();
        return Response.success(stats);
    }
    
    @GetMapping("/stats/distribution")
    public Response<?> getWarningLevelDistribution() {
        List<Map<String, Object>> distribution = emotionWarningService.getWarningLevelDistribution();
        return Response.success(distribution);
    }
}
