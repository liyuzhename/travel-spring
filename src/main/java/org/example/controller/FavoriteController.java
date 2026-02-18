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
     */
    @PostMapping("/{userId}")
    public Result<FavoriteResponse> addFavorite(
            @PathVariable("userId") Long userId,
            @Valid @RequestBody FavoriteRequest request) {
        FavoriteResponse response = favoriteService.addFavorite(userId, request);
        return Result.success(response, "收藏成功");
    }
    
    /**
     * 取消收藏（通过收藏ID）
     */
    @DeleteMapping("/{userId}/{favoriteId}")
    public Result<Void> removeFavorite(
            @PathVariable("userId") Long userId,
            @PathVariable("favoriteId") Long favoriteId) {
        favoriteService.removeFavorite(userId, favoriteId);
        return Result.success("取消收藏成功");
    }
    
    /**
     * 取消收藏（通过景点ID）
     */
    @DeleteMapping("/{userId}/attraction/{attractionId}")
    public Result<Void> removeFavoriteByAttractionId(
            @PathVariable("userId") Long userId,
            @PathVariable("attractionId") Long attractionId) {
        favoriteService.removeFavoriteByAttractionId(userId, attractionId);
        return Result.success("取消收藏成功");
    }
    
    /**
     * 获取用户收藏列表（分页）
     */
    @GetMapping("/{userId}/list")
    public Result<IPage<FavoriteResponse>> getUserFavorites(
            @PathVariable("userId") Long userId,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size) {
        IPage<FavoriteResponse> result = favoriteService.getUserFavorites(userId, page, size);
        return Result.success(result);
    }
    
    /**
     * 检查是否已收藏
     */
    @GetMapping("/{userId}/check/{attractionId}")
    public Result<Boolean> isFavorited(
            @PathVariable("userId") Long userId,
            @PathVariable("attractionId") Long attractionId) {
        boolean favorited = favoriteService.isFavorited(userId, attractionId);
        return Result.success(favorited);
    }
}
