package com.fangqingsong.service;

import com.fangqingsong.entity.PrivateChat;
import com.fangqingsong.entity.PrivateChatApply;
import com.fangqingsong.mapper.PrivateChatApplyMapper;
import com.fangqingsong.mapper.PrivateChatMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class PrivateChatService {

    @Resource
    private PrivateChatApplyMapper privateChatApplyMapper;

    @Resource
    private PrivateChatMapper privateChatMapper;

    public PrivateChatApply createApply(Long applicantId, Long targetId) {
        PrivateChatApply apply = new PrivateChatApply();
        apply.setApplicantId(applicantId);
        apply.setTargetId(targetId);
        apply.setStatus("pending");
        apply.setCreateTime(new Date());
        privateChatApplyMapper.insert(apply);
        return apply;
    }

    public void handleApply(Long applyId, String status) {
        PrivateChatApply apply = privateChatApplyMapper.selectById(applyId);
        if (apply != null) {
            apply.setStatus(status);
            privateChatApplyMapper.updateById(apply);
        }
    }

    public PrivateChatApply checkStatus(Long applicantId, Long targetId) {
        return privateChatApplyMapper.findByApplicantAndTarget(applicantId, targetId);
    }

    public List<PrivateChat> getMessages(Long senderId, Long receiverId) {
        return privateChatMapper.findBySenderAndReceiver(senderId, receiverId);
    }

    public PrivateChat sendMessage(Long senderId, Long receiverId, String message) {
        PrivateChat chat = new PrivateChat();
        chat.setSenderId(senderId);
        chat.setReceiverId(receiverId);
        chat.setMessage(message);
        chat.setCreateTime(new Date());
        privateChatMapper.insert(chat);
        return chat;
    }

    public List<PrivateChatApply> getMyUnHandledApply(Long targetId) {
        return privateChatApplyMapper.findByTargetId(targetId, "pending");
    }

    public PrivateChatApply checkApplyStatus(Long applyId) {
        return privateChatApplyMapper.selectById(applyId);
    }

    public void invalidatePrivateChat(Long applyId) {
        PrivateChatApply apply = privateChatApplyMapper.selectById(applyId);
        if (apply != null) {
            apply.setStatus("invalidated");
            privateChatApplyMapper.updateById(apply);
        }
    }

}