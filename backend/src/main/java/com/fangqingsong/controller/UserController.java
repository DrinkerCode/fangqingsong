package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.entity.User;
import com.fangqingsong.service.UserService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Resource
    private UserService userService;

    @GetMapping("/info")
    public Response<?> getUserInfo(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(userService.getUserInfo(userId));
    }

    @PostMapping("/update")
    public Response<?> updateUserInfo(HttpServletRequest request, @RequestBody User user) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updateUserInfo(userId, user);
        return Response.success(null);
    }

    @PostMapping("/update-nickname")
    public Response<?> updateNickname(HttpServletRequest request, @RequestParam String nickName) {
        Long userId = (Long) request.getAttribute("userId");
        userService.updateNickname(userId, nickName);
        return Response.success(null);
    }

}