package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 优惠券控制器（临时实现）
 */
@RestController
@RequestMapping("/api/coupons")
public class CouponController {

    /**
     * 获取我的优惠券列表
     */
    @GetMapping
    public Response<?> getCoupons() {
        // 临时模拟数据
        List<Map<String, Object>> coupons = new ArrayList<>();
        
        Map<String, Object> coupon1 = new HashMap<>();
        coupon1.put("id", 1);
        coupon1.put("name", "满 10 减 5 优惠券");
        coupon1.put("type", "满减券");
        coupon1.put("value", 5);
        coupon1.put("threshold", 10);
        coupon1.put("expireDate", "2026-05-01");
        coupon1.put("status", 1); // 1-未使用，2-已使用，3-已过期
        coupons.add(coupon1);
        
        Map<String, Object> coupon2 = new HashMap<>();
        coupon2.put("id", 2);
        coupon2.put("name", "新人专享券");
        coupon2.put("type", "折扣券");
        coupon2.put("value", 8);
        coupon2.put("threshold", 0);
        coupon2.put("expireDate", "2026-04-30");
        coupon2.put("status", 1);
        coupons.add(coupon2);
        
        return Response.success(coupons);
    }

    /**
     * 领取优惠券
     */
    @PostMapping("/collect")
    public Response<?> collectCoupon(@RequestBody Map<String, Object> data) {
        // TODO: 实现领取优惠券逻辑
        return Response.success(null);
    }

    /**
     * 使用优惠券
     */
    @PostMapping("/{id}/use")
    public Response<?> useCoupon(@PathVariable Long id) {
        // TODO: 实现使用优惠券逻辑
        return Response.success(null);
    }
}
