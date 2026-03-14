package org.example.service;

import org.example.dto.BannerResponse;

import java.util.List;

/**
 * 轮播图服务接口（前台）
 * 后台管理方法已迁移至 AdminService
 */
public interface BannerService {

    /**
     * 获取首页展示的轮播图列表（仅启用状态，按排序权重降序）
     */
    List<BannerResponse> getActiveBanners();
}
