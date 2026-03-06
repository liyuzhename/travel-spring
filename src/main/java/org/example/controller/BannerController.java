package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.dto.BannerResponse;
import org.example.dto.BannerSaveRequest;
import org.example.service.BannerService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图控制器
 */
@RestController
@RequiredArgsConstructor
public class BannerController {

    private final BannerService bannerService;

    // ==================== 前台接口 ====================

    /**
     * 获取首页启用的轮播图列表
     * GET /api/banner/list
     */
    @GetMapping("/api/banner/list")
    public Result<List<BannerResponse>> getActiveBanners() {
        return Result.success(bannerService.getActiveBanners());
    }

    // ==================== 后台管理接口 ====================

    /**
     * 获取全部轮播图（含禁用）
     * GET /api/admin/banner/list
     */
    @GetMapping("/api/admin/banner/list")
    public Result<List<BannerResponse>> getAllBanners() {
        return Result.success(bannerService.getAllBanners());
    }

    /**
     * 新增轮播图
     * POST /api/admin/banner
     */
    @PostMapping("/api/admin/banner")
    public Result<BannerResponse> createBanner(@Valid @RequestBody BannerSaveRequest request) {
        BannerResponse response = bannerService.createBanner(request);
        return Result.success(response, "轮播图新增成功");
    }

    /**
     * 编辑轮播图
     * PUT /api/admin/banner/{bannerId}
     */
    @PutMapping("/api/admin/banner/{bannerId}")
    public Result<BannerResponse> updateBanner(
            @PathVariable("bannerId") Long bannerId,
            @Valid @RequestBody BannerSaveRequest request) {
        BannerResponse response = bannerService.updateBanner(bannerId, request);
        return Result.success(response, "轮播图更新成功");
    }

    /**
     * 删除轮播图
     * DELETE /api/admin/banner/{bannerId}
     */
    @DeleteMapping("/api/admin/banner/{bannerId}")
    public Result<Void> deleteBanner(@PathVariable("bannerId") Long bannerId) {
        bannerService.deleteBanner(bannerId);
        return Result.success("轮播图删除成功");
    }

    /**
     * 修改轮播图状态（启用/禁用）
     * PUT /api/admin/banner/{bannerId}/status?status=0|1
     */
    @PutMapping("/api/admin/banner/{bannerId}/status")
    public Result<Void> updateBannerStatus(
            @PathVariable("bannerId") Long bannerId,
            @RequestParam("status") Integer status) {
        bannerService.updateBannerStatus(bannerId, status);
        return Result.success(status == 1 ? "轮播图已启用" : "轮播图已禁用");
    }
}
