package org.example.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.dto.FavoriteRequest;
import org.example.dto.FavoriteResponse;

/**
 * 收藏服务接口
 */
public interface FavoriteService {
    
    /**
     * 收藏景点
     * @param userId 用户ID
     * @param request 收藏请求
     * @return 收藏信息
     */
    FavoriteResponse addFavorite(Long userId, FavoriteRequest request);
    
    /**
     * 取消收藏
     * @param userId 用户ID
     * @param favoriteId 收藏ID
     */
    void removeFavorite(Long userId, Long favoriteId);
    
    /**
     * 根据景点ID取消收藏
     * @param userId 用户ID
     * @param attractionId 景点ID
     */
    void removeFavoriteByAttractionId(Long userId, Long attractionId);
    
    /**
     * 获取用户收藏列表（分页）
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页数量
     * @return 收藏列表
     */
    IPage<FavoriteResponse> getUserFavorites(Long userId, int page, int size);
    
    /**
     * 检查用户是否已收藏某景点
     * @param userId 用户ID
     * @param attractionId 景点ID
     * @return true-已收藏，false-未收藏
     */
    boolean isFavorited(Long userId, Long attractionId);
}
