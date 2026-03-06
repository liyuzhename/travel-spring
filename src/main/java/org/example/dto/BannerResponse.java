package org.example.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 轮播图响应DTO
 */
@Data
public class BannerResponse {

    private Long id;

    private String title;

    private String imageUrl;

    private String linkUrl;

    private Long attractionId;

    private String attractionName;

    private Integer sortOrder;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    private LocalDateTime createdTime;

    private LocalDateTime updatedTime;
}
