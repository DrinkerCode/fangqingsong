package com.fangqingsong.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.fangqingsong.entity.User;

public interface UserMapper extends BaseMapper<User> {
    User findByOpenid(String openid);

}