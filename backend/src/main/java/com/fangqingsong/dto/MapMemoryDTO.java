package com.fangqingsong.dto;

import lombok.Data;

@Data
public class MapMemoryDTO {
    private Double latitude;
    private Double longitude;
    private String imageUrl;  // 图片 URL
    private String content;
}
