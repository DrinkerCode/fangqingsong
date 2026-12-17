package com.fangqingsong.service;

import com.fangqingsong.entity.Chat;
import com.fangqingsong.mapper.ChatMapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;


import java.util.Date;
import java.util.List;

@Service
public class ChatService {

    @Resource
    private ChatMapper chatMapper;

    public List<Chat> getChatHistory(Long userId) {
        return chatMapper.findByUserId(userId);
    }

    public Chat sendMessage(Long userId, String message) {
        Chat chat = new Chat();
        chat.setUserId(userId);
        chat.setMessage(message);
        chat.setReply(generateReply(message));
        chat.setCreateTime(new Date());
        chatMapper.insert(chat);
        return chat;
    }

    private String generateReply(String message) {
        // 简单的回复逻辑，实际项目中可以使用更复杂的AI模型
        if (message.contains("你好") || message.contains("Hello")) {
            return "你好！有什么可以帮助你的吗？";
        } else if (message.contains("心情") || message.contains("情绪")) {
            return "我能理解你的感受，希望你能保持积极的心态！";
        } else if (message.contains("压力") || message.contains("焦虑")) {
            return "适当的压力是正常的，记得要照顾好自己，多休息哦！";
        } else {
            return "谢谢你的分享，我在这里倾听你！";
        }
    }

}