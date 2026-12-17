package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.service.BlessingService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/blessings")
public class BlessingAdminController {
    
    @Resource
    private BlessingService blessingService;
    
    @GetMapping("/trend/{userId}")
    public Response<?> getBlessingTrend(@PathVariable Long userId) {
        List<Map<String, Object>> trend = blessingService.getBlessingTrend(userId);
        return Response.success(trend);
    }
    
    @GetMapping("/records/{userId}")
    public Response<?> getUserBlessings(@PathVariable Long userId) {
        List<Map<String, Object>> blessings = blessingService.getUserBlessings(userId);
        return Response.success(blessings);
    }
    
    @GetMapping("/stats/overall")
    public Response<?> getOverallBlessingStats() {
        Map<String, Object> stats = blessingService.getOverallBlessingStats();
        return Response.success(stats);
    }
    
    @GetMapping("/stats/trend")
    public Response<?> getRecentBlessingTrend() {
        List<Map<String, Object>> trend = blessingService.getRecentBlessingTrend();
        return Response.success(trend);
    }
}
