package com.fangqingsong.controller;

import com.fangqingsong.common.Response;
import com.fangqingsong.service.ChatService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Resource
    private ChatService chatService;

    @GetMapping("/history")
    public Response<?> getChatHistory(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(chatService.getChatHistory(userId));
    }

    @PostMapping("/message")
    public Response<?> sendMessage(HttpServletRequest request, @RequestParam String message) {
        Long userId = (Long) request.getAttribute("userId");
        return Response.success(chatService.sendMessage(userId, message));
    }

}