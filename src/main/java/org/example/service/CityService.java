package org.example.service;

import org.example.dto.CityResponse;

import java.util.List;

/**
 * 城市服务接口
 */
public interface CityService {
    
    /**
     * 获取热门城市列表
     * @param limit 返回数量
     * @return 热门城市列表
     */
    List<CityResponse> getHotCities(int limit);
    
    /**
     * 搜索城市（模糊匹配）
     * @param keyword 关键词
     * @return 匹配的城市列表
     */
    List<CityResponse> searchCities(String keyword);
    
    /**
     * 获取城市详情
     * @param cityId 城市ID
     * @return 城市详情
     */
    CityResponse getCityDetail(Long cityId);
    
    /**
     * 获取所有城市列表
     * @return 所有城市列表
     */
    List<CityResponse> getAllCities();
}
