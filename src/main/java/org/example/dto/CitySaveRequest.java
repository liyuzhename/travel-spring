package org.example.dto;

import lombok.Data;

/**
 * 后台管理 - 城市新增/编辑请求DTO
 */
@Data
public class CitySaveRequest {

    /**
     * 城市名称（必填）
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
     * 城市封面图URL
     */
    private String coverImage;

    /**
     * 热度分数（影响热门城市排名）
     */
    private Integer hotScore;
}
