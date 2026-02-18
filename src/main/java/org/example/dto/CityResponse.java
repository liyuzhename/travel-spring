package org.example.dto;

import lombok.Data;

import java.util.List;

/**
 * 城市响应DTO
 */
@Data
public class CityResponse {
    
    /**
     * 城市ID
     */
    private Long id;
    
    /**
     * 城市名称
     */
    private String cityName;
    
    /**
     * 省份
     */
    private String province;
    
    /**
     * 城市描述
     */
    private String description;
    
    /**
     * 城市封面图
     */
    private String coverImage;
    
    /**
     * 热度分数
     */
    private Integer hotScore;
    
    /**
     * 景点数量
     */
    private Integer attractionCount;

    /**
     * 景点列表（城市详情接口使用）
     */
    private List<AttractionResponse> attractions;
}
