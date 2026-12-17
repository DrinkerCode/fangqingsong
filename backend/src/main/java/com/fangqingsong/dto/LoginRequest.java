package com.fangqingsong.dto;

import lombok.Data;

@Data
public class LoginRequest {
    // 微信登录字段（保留）
    private String code;
    private String nickName;
    private String avatarUrl;
    
    // 账号密码登录/注册字段
    private String username;
    private String password;
    
    // 注册专用字段
    private String realName;
    private String phone;
    private String avatar; // Base64 头像字符串
}