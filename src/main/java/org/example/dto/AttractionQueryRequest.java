package org.example.dto;

import lombok.Data;

import java.util.List;

/**
 * 景点查询请求DTO
 */
@Data
public class AttractionQueryRequest {
    
    /**
     * 城市ID（可选）
     */
    private Long cityId;
    
    /**
     * 景点名称关键词（可选）
     */
    private String keyword;
    
    /**
     * 标签筛选（可选）
     */
    private List<String> tags;
    
    /**
     * 排序字段（rating-评分，collectCount-收藏数，viewCount-浏览数）
     */
    private String sortBy;
    
    /**
     * 排序方向（asc-升序，desc-降序）
     */
    private String sortOrder = "desc";
    
    /**
     * 页码
     */
    private Integer page = 1;
    
    /**
     * 每页数量
     */
    private Integer size = 10;
}
