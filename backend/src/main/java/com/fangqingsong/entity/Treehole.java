package com.fangqingsong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("treehole")
public class Treehole {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String content;
    private String emotionType;
    private String imageBase64;
    private Boolean isNegative;
    private Date createTime;

}