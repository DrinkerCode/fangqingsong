package com.fangqingsong.interceptor;

import com.fangqingsong.utils.JwtUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;



@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Resource
    private JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader("Authorization");
        if (token == null || !token.startsWith("Bearer ")) {
            response.setStatus(401);
            response.getWriter().write("{\"code\": 401, \"message\": \"未授权\"}");
            return false;
        }

        token = token.substring(7);
        try {
            if (jwtUtil.isTokenExpired(token)) {
                response.setStatus(401);
                response.getWriter().write("{\"code\": 401, \"message\": \"token已过期\"}");
                return false;
            }
            Long userId = jwtUtil.getUserIdFromToken(token);
            request.setAttribute("userId", userId);
        } catch (Exception e) {
            response.setStatus(401);
            response.getWriter().write("{\"code\": 401, \"message\": \"token无效\"}");
            return false;
        }

        return true;
    }

}