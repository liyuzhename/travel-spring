package org.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.dto.FavoriteRequest;
import org.example.dto.FavoriteResponse;
import org.example.service.FavoriteService;
import org.springframework.web.bind.annotation.*;

/**
 * 收藏控制器
 */
@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {
    
    private final FavoriteService favoriteService;
    
    /**
     * 收藏景点
     * 这里暂时通过路径参数传递userId，后续可以通过JWT拦截器自动获取
     */
    @PostMapping("/{userId}")
    public Result<FavoriteResponse> addFavorite(
            @PathVariable Long userId,
            @Valid @RequestBody FavoriteRequest request) {
        FavoriteResponse response = favoriteService.addFavorite(userId, request);
        return Result.success(response, "收藏成功");
    }
    
    /**
     * 取消收藏（通过收藏ID）
     */
    @DeleteMapping("/{userId}/{favoriteId}")
    public Result<Void> removeFavorite(
            @PathVariable Long userId,
            @PathVariable Long favoriteId) {
        favoriteService.removeFavorite(userId, favoriteId);
        return Result.success("取消收藏成功");
    }
    
    /**
     * 取消收藏（通过景点ID）
     */
    @DeleteMapping("/{userId}/attraction/{attractionId}")
    public Result<Void> removeFavoriteByAttractionId(
            @PathVariable Long userId,
            @PathVariable Long attractionId) {
        favoriteService.removeFavoriteByAttractionId(userId, attractionId);
        return Result.success("取消收藏成功");
    }
    
    /**
     * 获取用户收藏列表（分页）
     */
    @GetMapping("/{userId}/list")
    public Result<IPage<FavoriteResponse>> getUserFavorites(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        IPage<FavoriteResponse> result = favoriteService.getUserFavorites(userId, page, size);
        return Result.success(result);
    }
    
    /**
     * 检查是否已收藏
     */
    @GetMapping("/{userId}/check/{attractionId}")
    public Result<Boolean> isFavorited(
            @PathVariable Long userId,
            @PathVariable Long attractionId) {
        boolean favorited = favoriteService.isFavorited(userId, attractionId);
        return Result.success(favorited);
    }
}
