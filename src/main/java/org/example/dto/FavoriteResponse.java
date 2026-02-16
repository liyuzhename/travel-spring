package org.example.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 收藏响应DTO
 */
@Data
public class FavoriteResponse {
    
    /**
     * 收藏ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 景点ID
     */
    private Long attractionId;
    
    /**
     * 景点名称（关联查询）
     */
    private String attractionName;
    
    /**
     * 景点封面图（关联查询）
     */
    private String attractionImage;
    
    /**
     * 景点所属城市（关联查询）
     */
    private String cityName;
    
    /**
     * 收藏时间
     */
    private LocalDateTime createdTime;
}
