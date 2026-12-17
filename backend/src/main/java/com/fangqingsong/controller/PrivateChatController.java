package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.service.PrivateChatService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
@RestController
@RequestMapping("/api/private-chat")
public class PrivateChatController {

    @Resource
    private PrivateChatService privateChatService;

    @PostMapping("/apply")
    public Response<?> createApply(HttpServletRequest request, @RequestParam Long targetId) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(privateChatService.createApply(userId, targetId));
    }

    @PostMapping("/handle-apply")
    public Response<?> handleApply(@RequestParam Long applyId, @RequestParam String status) {
        privateChatService.handleApply(applyId, status);
        return Response.success(null);
    }

    @GetMapping("/status")
    public Response<?> checkStatus(HttpServletRequest request, @RequestParam Long targetId) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(privateChatService.checkStatus(userId, targetId));
    }

    @GetMapping("/messages")
    public Response<?> getMessages(HttpServletRequest request, @RequestParam Long targetId) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(privateChatService.getMessages(userId, targetId));
    }

    @PostMapping("/message")
    public Response<?> sendMessage(HttpServletRequest request, @RequestParam Long receiverId, @RequestParam String message) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(privateChatService.sendMessage(userId, receiverId, message));
    }

    @GetMapping("/my-unhandled-apply")
    public Response<?> getMyUnHandledApply(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(privateChatService.getMyUnHandledApply(userId));
    }

    @GetMapping("/apply-status")
    public Response<?> checkApplyStatus(@RequestParam Long applyId) {
        return Response.success(privateChatService.checkApplyStatus(applyId));
    }

    @PostMapping("/invalidate")
    public Response<?> invalidatePrivateChat(@RequestParam Long applyId) {
        privateChatService.invalidatePrivateChat(applyId);
        return Response.success(null);
    }

}