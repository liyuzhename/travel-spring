package org.example.dto;

import lombok.Data;

/**
 * 后台管理 - 城市分页查询请求DTO
 */
@Data
public class AdminCityQueryRequest {

    /**
     * 搜索关键词（城市名称或省份模糊匹配）
     */
    private String keyword;

    /**
     * 页码，默认1
     */
    private Integer page = 1;

    /**
     * 每页数量，默认10
     */
    private Integer size = 10;
}
