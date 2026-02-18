package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.dto.CityResponse;
import org.example.service.CityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 城市控制器
 */
@RestController
@RequestMapping("/api/city")
@RequiredArgsConstructor
public class CityController {
    
    private final CityService cityService;
    
    /**
     * 获取热门城市列表
     */
    @GetMapping("/hot")
    public Result<List<CityResponse>> getHotCities(
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        List<CityResponse> cities = cityService.getHotCities(limit);
        return Result.success(cities);
    }
    
    /**
     * 搜索城市（模糊匹配）
     */
    @GetMapping("/search")
    public Result<List<CityResponse>> searchCities(
            @RequestParam(value = "keyword") String keyword) {
        List<CityResponse> cities = cityService.searchCities(keyword);
        return Result.success(cities);
    }
    
    /**
     * 获取城市详情
     */
    @GetMapping("/{cityId}")
    public Result<CityResponse> getCityDetail(@PathVariable("cityId") Long cityId) {
        CityResponse city = cityService.getCityDetail(cityId);
        return Result.success(city);
    }
    
    /**
     * 获取所有城市列表
     */
    @GetMapping("/list")
    public Result<List<CityResponse>> getAllCities() {
        List<CityResponse> cities = cityService.getAllCities();
        return Result.success(cities);
    }
}
