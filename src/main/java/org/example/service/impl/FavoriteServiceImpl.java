package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.FavoriteRequest;
import org.example.dto.FavoriteResponse;
import org.example.entity.Attraction;
import org.example.entity.Favorite;
import org.example.exception.BusinessException;
import org.example.mapper.AttractionMapper;
import org.example.mapper.FavoriteMapper;
import org.example.mapper.UserMapper;
import org.example.service.FavoriteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;

/**
 * 收藏服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {
    
    private final FavoriteMapper favoriteMapper;
    private final UserMapper userMapper;
    private final AttractionMapper attractionMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FavoriteResponse addFavorite(Long userId, FavoriteRequest request) {
        log.info("添加收藏，用户ID: {}, 景点ID: {}", userId, request.getAttractionId());
        
        // 1. 检查用户是否存在
        if (userMapper.selectById(userId) == null) {
            log.warn("用户不存在，用户ID: {}", userId);
            throw new BusinessException("用户不存在");
        }
        
        // 2. 检查是否已收藏（防重复）
        LambdaQueryWrapper<Favorite> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(Favorite::getUserId, userId)
                .eq(Favorite::getAttractionId, request.getAttractionId());
        
        Favorite existing = favoriteMapper.selectOne(checkWrapper);
        if (existing != null) {
            log.warn("该景点已被收藏，用户ID: {}, 景点ID: {}", userId, request.getAttractionId());
            throw new BusinessException("该景点已被收藏");
        }
        
        // 3. 创建收藏记录
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setAttractionId(request.getAttractionId());
        
        int result = favoriteMapper.insert(favorite);
        if (result <= 0) {
            log.error("添加收藏失败，用户ID: {}, 景点ID: {}", userId, request.getAttractionId());
            throw new BusinessException("添加收藏失败");
        }
        
        // 4. 同步更新景点收藏计数
        attractionMapper.update(null, new LambdaUpdateWrapper<Attraction>()
                .eq(Attraction::getId, request.getAttractionId())
                .setSql("collect_count = collect_count + 1"));
        
        log.info("添加收藏成功，收藏ID: {}", favorite.getId());
        
        // 4. 构建响应
        FavoriteResponse response = new FavoriteResponse();
        response.setId(favorite.getId());
        response.setUserId(favorite.getUserId());
        response.setAttractionId(favorite.getAttractionId());
        response.setCreatedTime(favorite.getCreatedTime());
        
        return response;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFavorite(Long userId, Long favoriteId) {
        log.info("取消收藏，用户ID: {}, 收藏ID: {}", userId, favoriteId);
        
        // 1. 查询收藏记录
        Favorite favorite = favoriteMapper.selectById(favoriteId);
        if (favorite == null) {
            log.warn("收藏记录不存在，收藏ID: {}", favoriteId);
            throw new BusinessException("收藏记录不存在");
        }
        
        // 2. 检查是否是当前用户的收藏
        if (!favorite.getUserId().equals(userId)) {
            log.warn("无权删除该收藏，用户ID: {}, 收藏ID: {}", userId, favoriteId);
            throw new BusinessException("无权删除该收藏");
        }
        
        // 3. 删除收藏
        int result = favoriteMapper.deleteById(favoriteId);
        if (result <= 0) {
            log.error("取消收藏失败，收藏ID: {}", favoriteId);
            throw new BusinessException("取消收藏失败");
        }
        
        // 4. 同步更新景点收藏计数
        attractionMapper.update(null, new LambdaUpdateWrapper<Attraction>()
                .eq(Attraction::getId, favorite.getAttractionId())
                .gt(Attraction::getCollectCount, 0)
                .setSql("collect_count = collect_count - 1"));
        
        log.info("取消收藏成功，收藏ID: {}", favoriteId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFavoriteByAttractionId(Long userId, Long attractionId) {
        log.info("根据景点ID取消收藏，用户ID: {}, 景点ID: {}", userId, attractionId);
        
        // 1. 查询收藏记录
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
                .eq(Favorite::getAttractionId, attractionId);
        
        Favorite favorite = favoriteMapper.selectOne(wrapper);
        if (favorite == null) {
            log.warn("收藏记录不存在，用户ID: {}, 景点ID: {}", userId, attractionId);
            throw new BusinessException("未收藏该景点");
        }
        
        // 2. 删除收藏
        int result = favoriteMapper.delete(wrapper);
        if (result <= 0) {
            log.error("取消收藏失败，用户ID: {}, 景点ID: {}", userId, attractionId);
            throw new BusinessException("取消收藏失败");
        }
        
        // 3. 同步更新景点收藏计数
        attractionMapper.update(null, new LambdaUpdateWrapper<Attraction>()
                .eq(Attraction::getId, attractionId)
                .gt(Attraction::getCollectCount, 0)
                .setSql("collect_count = collect_count - 1"));
        
        log.info("取消收藏成功，用户ID: {}, 景点ID: {}", userId, attractionId);
    }
    
    @Override
    public IPage<FavoriteResponse> getUserFavorites(Long userId, int page, int size) {
        log.info("获取用户收藏列表，用户ID: {}, 页码: {}, 每页数量: {}", userId, page, size);
        
        // 1. 检查用户是否存在
        if (userMapper.selectById(userId) == null) {
            log.warn("用户不存在，用户ID: {}", userId);
            throw new BusinessException("用户不存在");
        }
        
        // 2. 分页查询收藏列表
        Page<FavoriteResponse> pageParam = new Page<>(page, size);
        IPage<FavoriteResponse> result = favoriteMapper.selectFavoritesByUserId(pageParam, userId);
        
        log.info("获取用户收藏列表成功，用户ID: {}, 总数: {}", userId, result.getTotal());
        return result;
    }
    
    @Override
    public boolean isFavorited(Long userId, Long attractionId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
                .eq(Favorite::getAttractionId, attractionId);
        return favoriteMapper.selectCount(wrapper) > 0;
    }

    @Override
    public Set<Long> batchGetFavoritedIds(Long userId, Collection<Long> attractionIds) {
        if (userId == null || attractionIds == null || attractionIds.isEmpty()) {
            return Collections.emptySet();
        }
        return favoriteMapper.selectFavoritedAttractionIds(userId, attractionIds);
    }
}
