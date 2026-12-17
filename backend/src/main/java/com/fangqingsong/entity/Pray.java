package com.fangqingsong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("pray")
public class Pray {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String content;
    private String fortuneResult;
    private Date createTime;

}