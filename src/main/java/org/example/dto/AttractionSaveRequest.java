package org.example.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 后台管理 - 景点新增/编辑请求DTO
 */
@Data
public class AttractionSaveRequest {

    /**
     * 所属城市ID（必填）
     */
    private Long cityId;

    /**
     * 景点名称（必填）
     */
    private String name;

    /**
     * 景点描述
     */
    private String description;

    /**
     * 景点图片URL列表
     */
    private List<String> images;

    /**
     * 景点标签列表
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
}
