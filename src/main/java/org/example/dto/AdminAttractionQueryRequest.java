package org.example.dto;

import lombok.Data;

/**
 * 后台景点列表查询请求DTO
 */
@Data
public class AdminAttractionQueryRequest {

    /** 页码，从1开始 */
    private Integer page = 1;

    /** 每页条数 */
    private Integer size = 10;

    /** 景点名称模糊搜索（可选） */
    private String keyword;

    /** 按城市ID筛选（可选） */
    private Long cityId;
}
