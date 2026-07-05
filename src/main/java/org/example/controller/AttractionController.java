package org.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.dto.AttractionQueryRequest;
import org.example.dto.AttractionResponse;
import org.example.service.AttractionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 景点控制器
 */
@RestController
@RequestMapping("/api/attraction")
@RequiredArgsConstructor
public class AttractionController {
    
    private final AttractionService attractionService;
    
    /**
     * 查询景点列表（分页、筛选、排序）
     * 这里暂时通过请求参数传递userId，后续可以通过JWT拦截器自动获取
     */
    @GetMapping("/list")
    public Result<IPage<AttractionResponse>> queryAttractions(
            AttractionQueryRequest request,
            @RequestParam(value = "userId", required = false) Long userId) {
        IPage<AttractionResponse> page = attractionService.queryAttractions(request, userId);
        return Result.success(page);
    }
    
    /**
     * 获取景点详情
     * 这里暂时通过请求参数传递userId，后续可以通过JWT拦截器自动获取
     */
    @GetMapping("/{attractionId}")
    public Result<AttractionResponse> getAttractionDetail(
            @PathVariable(value = "attractionId") Long attractionId,
            @RequestParam(value = "userId", required = false) Long userId) {
        // 先增加浏览次数，再查询详情，确保返回的 viewCount 是最新值
        attractionService.increaseViewCount(attractionId);
        AttractionResponse attraction = attractionService.getAttractionDetail(attractionId, userId);
        return Result.success(attraction);
    }
    
    /**
     * 基于用户偏好的智能推荐
     */
    @GetMapping("/recommend")
    public Result<List<AttractionResponse>> recommendAttractions(
            @RequestParam(value = "userId", required = false) Long userId,
            @RequestParam(value = "cityId", required = false) Long cityId,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        List<AttractionResponse> attractions = attractionService.recommendAttractions(userId, cityId, limit);
        return Result.success(attractions);
    }
    
    /**
     * 热门景点排行榜
     */
    @GetMapping("/hot")
    public Result<List<AttractionResponse>> getHotAttractions(
            @RequestParam(value = "cityId", required = false) Long cityId,
            @RequestParam(value = "limit", defaultValue = "10") int limit) {
        List<AttractionResponse> attractions = attractionService.getHotAttractions(cityId, limit);
        return Result.success(attractions);
    }
    
    /**
     * 获取所有可用标签（供偏好设置页面展示真实选项）
     */
    @GetMapping("/tags")
    public Result<List<String>> getAvailableTags() {
        return Result.success(attractionService.getAvailableTags());
    }

    /**
     * 相似景点推荐
     */
    @GetMapping("/{attractionId}/similar")
    public Result<List<AttractionResponse>> getSimilarAttractions(
            @PathVariable(value = "attractionId") Long attractionId,
            @RequestParam(value = "limit", defaultValue = "10") int limit,
            @RequestParam(value = "userId", required = false) Long userId) {
        List<AttractionResponse> attractions = attractionService.getSimilarAttractions(attractionId, limit, userId);
        return Result.success(attractions);
    }
}
