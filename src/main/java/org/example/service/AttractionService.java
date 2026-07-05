package org.example.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.dto.AttractionQueryRequest;
import org.example.dto.AttractionResponse;

import java.util.List;

/**
 * 景点服务接口
 */
public interface AttractionService {
    
    /**
     * 查询景点列表（分页、筛选、排序）
     * @param request 查询请求
     * @param userId 用户ID（可选，用于判断是否收藏）
     * @return 景点列表
     */
    IPage<AttractionResponse> queryAttractions(AttractionQueryRequest request, Long userId);
    
    /**
     * 获取景点详情
     * @param attractionId 景点ID
     * @param userId 用户ID（可选，用于判断是否收藏）
     * @return 景点详情
     */
    AttractionResponse getAttractionDetail(Long attractionId, Long userId);
    
    /**
     * 增加景点浏览次数
     * @param attractionId 景点ID
     */
    void increaseViewCount(Long attractionId);
    
    /**
     * 基于用户偏好的智能推荐景点
     * @param userId 用户ID（可选）
     * @param cityId 城市ID（可选，为空则全站推荐）
     * @param limit 推荐数量
     * @return 推荐景点列表
     */
    List<AttractionResponse> recommendAttractions(Long userId, Long cityId, int limit);
    
    /**
     * 获取热门景点排行榜
     * @param cityId 城市ID（可选，为空则全站排行）
     * @param limit 返回数量
     * @return 热门景点列表
     */
    List<AttractionResponse> getHotAttractions(Long cityId, int limit);
    
    /**
     * 获取相似景点推荐
     * @param attractionId 景点ID
     * @param limit 推荐数量
     * @param userId 用户ID（可选，用于判断是否收藏）
     * @return 相似景点列表
     */
    List<AttractionResponse> getSimilarAttractions(Long attractionId, int limit, Long userId);

    /**
     * 获取数据库中所有景点的去重标签列表，供前端偏好选择使用
     * @return 所有可用标签（去重、排序）
     */
    List<String> getAvailableTags();
}
