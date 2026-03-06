package org.example.service;

import org.example.dto.BannerResponse;
import org.example.dto.BannerSaveRequest;

import java.util.List;

/**
 * 轮播图服务接口
 */
public interface BannerService {

    /**
     * 获取首页展示的轮播图列表（仅启用状态，按排序权重降序）
     */
    List<BannerResponse> getActiveBanners();

    /**
     * 后台管理 - 获取全部轮播图列表（含禁用状态）
     */
    List<BannerResponse> getAllBanners();

    /**
     * 后台管理 - 新增轮播图
     */
    BannerResponse createBanner(BannerSaveRequest request);

    /**
     * 后台管理 - 编辑轮播图
     */
    BannerResponse updateBanner(Long bannerId, BannerSaveRequest request);

    /**
     * 后台管理 - 删除轮播图
     */
    void deleteBanner(Long bannerId);

    /**
     * 后台管理 - 修改轮播图状态（启用/禁用）
     */
    void updateBannerStatus(Long bannerId, Integer status);
}
