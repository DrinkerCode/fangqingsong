package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.service.SignInService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/attendance")
public class AttendanceController {
    
    @Resource
    private SignInService signInService;
    
    @GetMapping("/trend/{userId}")
    public Response<?> getAttendanceTrend(@PathVariable Long userId) {
        List<Map<String, Object>> trend = signInService.getAttendanceTrend(userId);
        return Response.success(trend);
    }
    
    @GetMapping("/total-days/{userId}")
    public Response<?> getTotalAttendanceDays(@PathVariable Long userId) {
        Integer totalDays = signInService.getTotalAttendanceDays(userId);
        return Response.success(totalDays);
    }
    
    @GetMapping("/records/{userId}")
    public Response<?> getUserAttendanceRecords(@PathVariable Long userId) {
        List<Map<String, Object>> records = signInService.getUserAttendanceRecords(userId);
        return Response.success(records);
    }
    
    @GetMapping("/stats/overall")
    public Response<?> getOverallAttendanceStats() {
        Map<String, Object> stats = signInService.getOverallAttendanceStats();
        return Response.success(stats);
    }
    
    @GetMapping("/stats/trend")
    public Response<?> getRecentAttendanceTrend() {
        List<Map<String, Object>> trend = signInService.getRecentAttendanceTrend();
        return Response.success(trend);
    }
}
