package com.fangqingsong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("private_chat_apply")
public class PrivateChatApply {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long applicantId;
    private Long targetId;
    private String status;
    private Date createTime;

}