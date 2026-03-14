package org.example.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.dto.*;

import java.util.List;

/**
 * 后台管理服务接口
 */
public interface AdminService {

    // ==================== 4.1 景点数据管理 ====================

    /**
     * 分页查询景点列表（支持关键词和城市筛选）
     */
    IPage<AttractionResponse> listAttractions(AdminAttractionQueryRequest request);

    /**
     * 新增景点
     */
    AttractionResponse createAttraction(AttractionSaveRequest request);

    /**
     * 编辑景点
     */
    AttractionResponse updateAttraction(Long attractionId, AttractionSaveRequest request);

    /**
     * 删除景点（逻辑删除）
     */
    void deleteAttraction(Long attractionId);

    // ==================== 4.2 城市数据管理 ====================

    /**
     * 分页查询城市列表（支持关键词搜索）
     */
    IPage<CityResponse> listCities(AdminCityQueryRequest request);

    /**
     * 新增城市
     */
    CityResponse createCity(CitySaveRequest request);

    /**
     * 编辑城市
     */
    CityResponse updateCity(Long cityId, CitySaveRequest request);

    /**
     * 删除城市（逻辑删除）
     */
    void deleteCity(Long cityId);

    // ==================== 4.3 用户管理 ====================

    /**
     * 分页查询用户列表（支持关键词和状态筛选）
     */
    IPage<AdminUserResponse> listUsers(AdminUserQueryRequest request);

    /**
     * 启用或禁用用户
     *
     * @param userId 用户ID
     * @param status 目标状态：0-禁用，1-启用
     */
    void updateUserStatus(Long userId, Integer status);

    /**
     * 查询用户行为统计（评论数、收藏数）
     */
    AdminUserResponse getUserStats(Long userId);

    // ==================== 4.4 评论审核 ====================

    /**
     * 分页查询全站评论（支持按景点/用户/关键词筛选）
     */
    IPage<AdminCommentResponse> listComments(AdminCommentQueryRequest request);

    /**
     * 管理员删除评论（逻辑删除，无需校验评论归属）
     */
    void deleteComment(Long commentId);

    // ==================== 4.5 数据统计 ====================

    /**
     * 获取基础统计指标 + 热门排行 + 近7天趋势
     */
    AdminStatisticsResponse getStatistics();

    // ==================== 4.6 轮播图管理 ====================

    /**
     * 获取全部轮播图列表（含禁用状态）
     */
    List<BannerResponse> getAllBanners();

    /**
     * 新增轮播图
     */
    BannerResponse createBanner(BannerSaveRequest request);

    /**
     * 编辑轮播图
     */
    BannerResponse updateBanner(Long bannerId, BannerSaveRequest request);

    /**
     * 删除轮播图
     */
    void deleteBanner(Long bannerId);

    /**
     * 修改轮播图状态（0-禁用 1-启用）
     */
    void updateBannerStatus(Long bannerId, Integer status);
}
