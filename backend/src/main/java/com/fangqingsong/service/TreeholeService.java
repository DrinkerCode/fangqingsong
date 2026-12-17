package com.fangqingsong.service;

import com.fangqingsong.entity.Treehole;
import com.fangqingsong.mapper.TreeholeMapper;
import com.fangqingsong.service.EmotionWarningService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class TreeholeService {

    @Resource
    private TreeholeMapper treeholeMapper;
    
    @Resource
    private EmotionWarningService emotionWarningService;

    public Treehole saveRecord(Long userId, String content, String emotionType, String imageBase64, Boolean isNegative) {
        Treehole treehole = new Treehole();
        treehole.setUserId(userId);
        treehole.setContent(content);
        treehole.setEmotionType(emotionType);
        treehole.setImageBase64(imageBase64);
        treehole.setIsNegative(isNegative != null ? isNegative : false);
        treehole.setCreateTime(new Date());
        treeholeMapper.insert(treehole);
        
        System.out.println("===== 树洞记录保存完成 =====");
        System.out.println("treeholeId: " + treehole.getId());
        System.out.println("isNegative: " + treehole.getIsNegative());
        System.out.println("emotionType: " + emotionType);
        
        // 如果是消极情绪，创建情绪警告记录
        if (treehole.getIsNegative() && emotionType != null && !emotionType.isEmpty()) {
            System.out.println("✓ 检测到消极情绪，准备创建预警记录...");
            try {
                // 根据情绪类型判断警告等级
                String warningLevel = determineWarningLevel(emotionType);
                System.out.println("警告等级：" + warningLevel);
                Long warningId = emotionWarningService.submitWarning(userId, content, emotionType, warningLevel);
                System.out.println("✓ 已创建情绪警告记录，ID: " + warningId);
            } catch (Exception e) {
                System.err.println("✗ 创建情绪警告失败：" + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.out.println("ℹ 非消极情绪，跳过预警记录创建");
        }
        
        return treehole;
    }
    
    // 根据情绪类型判断警告等级
    private String determineWarningLevel(String emotionType) {
        if (emotionType.contains("极度") || emotionType.contains("严重") || emotionType.contains("绝望")) {
            return "高危";
        } else if (emotionType.contains("中度") || emotionType.contains("明显")) {
            return "中等";
        } else {
            return "一般";
        }
    }

    public List<Treehole> getHistoryRecords(Long userId) {
        return treeholeMapper.findByUserId(userId);
    }

    public void deleteRecord(Long id, Long userId) {
        Treehole treehole = treeholeMapper.selectById(id);
        if (treehole != null && treehole.getUserId().equals(userId)) {
            // 只删除树洞记录，不删除情绪警告记录
            treeholeMapper.deleteById(id);
            System.out.println("✓ 树洞记录已删除，情绪警告记录保留");
        }
    }

    public Treehole updateRecord(Long id, Long userId, String content, String emotionType, String imageBase64, Boolean isNegative) {
        Treehole treehole = treeholeMapper.selectById(id);
        if (treehole != null && treehole.getUserId().equals(userId)) {
            treehole.setContent(content);
            treehole.setEmotionType(emotionType);
            treehole.setImageBase64(imageBase64);
            treehole.setIsNegative(isNegative != null ? isNegative : false);
            treeholeMapper.updateById(treehole);
            return treehole;
        } else {
            throw new RuntimeException("记录不存在或无权操作");
        }
    }

}