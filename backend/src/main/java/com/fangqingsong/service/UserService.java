package com.fangqingsong.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.fangqingsong.dto.LoginRequest;
import com.fangqingsong.dto.LoginResponse;
import com.fangqingsong.entity.User;
import com.fangqingsong.mapper.UserMapper;
import com.fangqingsong.utils.JwtUtil;
import com.fangqingsong.utils.WechatUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import jakarta.annotation.Resource;

@Service
public class UserService {

    @Resource
    private UserMapper userMapper;

    @Resource
    private JwtUtil jwtUtil;

    @Resource
    private WechatUtil wechatUtil;

    public LoginResponse wechatLogin(LoginRequest request) {
        String openid = wechatUtil.getOpenid(request.getCode());
        if (openid == null) {
            throw new RuntimeException("获取 openid 失败");
        }
    
        User user = userMapper.findByOpenid(openid);
        if (user == null) {
            user = new User();
            user.setOpenid(openid);
            user.setRealName(request.getNickName());
            user.setAvatar(request.getAvatarUrl());
            userMapper.insert(user);
        } else {
            user.setRealName(request.getNickName());
            user.setAvatar(request.getAvatarUrl());
            userMapper.updateById(user);
        }
    
        String token = jwtUtil.generateToken(user.getId());
        return new LoginResponse(token, user);
    }
    
    /**
     * 账号密码登录
     */
    public LoginResponse loginByUsernamePassword(LoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();
            
        // 查询用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        User user = userMapper.selectOne(queryWrapper);
            
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
            
        // 验证密码（MD5 加密）
        String encryptedPassword = DigestUtils.md5DigestAsHex(password.getBytes());
        if (!encryptedPassword.equals(user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
            
        // 生成 token
        String token = jwtUtil.generateToken(user.getId());
        return new LoginResponse(token, user);
    }
    
    /**
     * 用户注册
     */
    @Transactional
    public LoginResponse register(LoginRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();
        String realName = request.getRealName();
        String phone = request.getPhone();
        String avatar = request.getAvatar();
            
        // 检查用户名是否已存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("username", username);
        User existingUser = userMapper.selectOne(queryWrapper);
            
        if (existingUser != null) {
            throw new RuntimeException("用户名已被使用");
        }
            
        // 检查手机号是否已存在（可选）
        if (phone != null && !phone.isEmpty()) {
            queryWrapper.clear();
            queryWrapper.eq("phone", phone);
            User existingPhone = userMapper.selectOne(queryWrapper);
            if (existingPhone != null) {
                throw new RuntimeException("手机号已被使用");
            }
        }
            
        // 创建新用户
        User newUser = new User();
        newUser.setUsername(username);
        newUser.setPassword(DigestUtils.md5DigestAsHex(password.getBytes())); // MD5 加密
        newUser.setRealName(realName);
        newUser.setPhone(phone);
        newUser.setAvatar(avatar); // base64 头像
        newUser.setOpenid("user_" + System.currentTimeMillis()); // 生成唯一 openid
            
        userMapper.insert(newUser);
            
        // 生成 token
        String token = jwtUtil.generateToken(newUser.getId());
        return new LoginResponse(token, newUser);
    }

    public User getUserInfo(Long userId) {
        return userMapper.selectById(userId);
    }

    public void updateUserInfo(Long userId, User user) {
        user.setId(userId);
        userMapper.updateById(user);
    }

    public void updateNickname(Long userId, String nickName) {
        User user = new User();
        user.setId(userId);
        user.setRealName(nickName);
        userMapper.updateById(user);
    }

}