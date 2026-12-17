package com.fangqingsong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("blessing")
public class Blessing {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String content;
    private Date createTime;
}
