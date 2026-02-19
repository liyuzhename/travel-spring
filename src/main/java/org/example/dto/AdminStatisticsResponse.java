package org.example.dto;

import lombok.Data;

import java.util.List;

/**
 * 后台管理 - 数据统计响应DTO
 */
@Data
public class AdminStatisticsResponse {

    /**
     * 注册用户总数
     */
    private Long totalUsers;

    /**
     * 景点总数
     */
    private Long totalAttractions;

    /**
     * 评论总数
     */
    private Long totalComments;

    /**
     * 收藏总数
     */
    private Long totalFavorites;

    /**
     * 热门城市排行（按热度分+景点数排序）
     */
    private List<CityResponse> hotCities;

    /**
     * 热门景点排行（按收藏数+评论数+评分排序）
     */
    private List<AttractionResponse> hotAttractions;

    /**
     * 近期趋势（按天统计，最近N天）
     */
    private List<TrendItem> trend;

    /**
     * 趋势统计项
     */
    @Data
    public static class TrendItem {

        /**
         * 日期（格式：yyyy-MM-dd）
         */
        private String date;

        /**
         * 当天新增用户数
         */
        private Long newUsers;

        /**
         * 当天新增评论数
         */
        private Long newComments;

        /**
         * 当天新增收藏数
         */
        private Long newFavorites;
    }
}
