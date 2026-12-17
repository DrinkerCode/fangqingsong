package com.fangqingsong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("emotion_warning")
public class EmotionWarning {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String content;
    private String emotionType;
    private String warningLevel;
    private Integer isProcessed;
    private String processRemark;
    private Date createTime;
    private Date processTime;
}
