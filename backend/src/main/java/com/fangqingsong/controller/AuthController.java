package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.dto.LoginRequest;
import com.fangqingsong.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Resource
    private UserService userService;

    /**
     * 微信登录（保留）
     */
    @PostMapping("/wechat-login")
    public Response<?> wechatLogin(@RequestBody LoginRequest request) {
        try {
            return Response.success(userService.wechatLogin(request));
        } catch (Exception e) {
            return Response.error(e.getMessage());
        }
    }

    /**
     * 账号密码登录（新增）
     */
    @PostMapping("/login")
    public Response<?> login(@RequestBody LoginRequest request) {
        try {
            // 验证用户名和密码
            if (request.getUsername() == null || request.getPassword() == null) {
                return Response.error("用户名或密码不能为空");
            }
            
            return Response.success(userService.loginByUsernamePassword(request));
        } catch (Exception e) {
            return Response.error(e.getMessage());
        }
    }

    /**
     * 用户注册（新增）
     */
    @PostMapping("/register")
    public Response<?> register(@RequestBody LoginRequest request) {
        try {
            // 验证必填字段
            if (request.getUsername() == null || request.getPassword() == null) {
                return Response.error("用户名和密码不能为空");
            }
            
            if (request.getRealName() == null) {
                return Response.error("真实姓名不能为空");
            }
            
            // 调用注册服务
            return Response.success(userService.register(request));
        } catch (Exception e) {
            return Response.error(e.getMessage());
        }
    }

}
