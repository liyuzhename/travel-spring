package org.example.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 景点响应DTO
 */
@Data
public class AttractionResponse {
    
    /**
     * 景点ID
     */
    private Long id;
    
    /**
     * 所属城市ID
     */
    private Long cityId;
    
    /**
     * 城市名称
     */
    private String cityName;
    
    /**
     * 景点名称
     */
    private String name;
    
    /**
     * 景点描述
     */
    private String description;
    
    /**
     * 景点图片列表
     */
    private List<String> images;
    
    /**
     * 景点标签
     */
    private List<String> tags;
    
    /**
     * 评分（0-5分）
     */
    private BigDecimal rating;
    
    /**
     * 详细地址
     */
    private String address;
    
    /**
     * 开放时间
     */
    private String openingHours;
    
    /**
     * 门票价格
     */
    private String ticketPrice;
    
    /**
     * 浏览次数
     */
    private Integer viewCount;
    
    /**
     * 收藏次数
     */
    private Integer collectCount;
    
    /**
     * 评论次数
     */
    private Integer commentCount;
    
    /**
     * 是否已收藏（需要登录用户才有值）
     */
    private Boolean isFavorited;
}
