package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.dto.BannerResponse;
import org.example.service.BannerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 轮播图前台控制器
 * 后台管理接口已迁移至 AdminController（/api/admin/banner/*）
 */
@RestController
@RequestMapping("/api/banner")
@RequiredArgsConstructor
public class BannerController {

    private final BannerService bannerService;

    /**
     * 获取首页启用的轮播图列表
     * GET /api/banner/list
     */
    @GetMapping("/list")
    public Result<List<BannerResponse>> getActiveBanners() {
        return Result.success(bannerService.getActiveBanners());
    }
}
