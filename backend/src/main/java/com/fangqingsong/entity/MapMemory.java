package com.fangqingsong.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("map_memory")
public class MapMemory {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Double latitude;
    private Double longitude;
    private String imageUrl;  // 图片 URL，存储在 uploads/ 目录
    private String content;
    private Date createTime;

}