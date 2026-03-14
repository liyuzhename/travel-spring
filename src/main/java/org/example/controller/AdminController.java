package org.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.dto.*;
import org.example.service.AdminService;
import org.springframework.web.bind.annotation.*;

/**
 * 后台管理控制器
 * 所有接口路径前缀：/api/admin
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ==================== 4.1 景点数据管理 ====================

    /**
     * 分页查询景点列表（支持关键词和城市筛选）
     * GET /api/admin/attraction/list
     */
    @GetMapping("/attraction/list")
    public Result<IPage<AttractionResponse>> listAttractions(AdminAttractionQueryRequest request) {
        IPage<AttractionResponse> page = adminService.listAttractions(request);
        return Result.success(page);
    }

    /**
     * 新增景点
     * POST /api/admin/attraction
     */
    @PostMapping("/attraction")
    public Result<AttractionResponse> createAttraction(@RequestBody AttractionSaveRequest request) {
        AttractionResponse response = adminService.createAttraction(request);
        return Result.success(response, "景点新增成功");
    }

    /**
     * 编辑景点
     * PUT /api/admin/attraction/{attractionId}
     */
    @PutMapping("/attraction/{attractionId}")
    public Result<AttractionResponse> updateAttraction(
            @PathVariable("attractionId") Long attractionId,
            @RequestBody AttractionSaveRequest request) {
        AttractionResponse response = adminService.updateAttraction(attractionId, request);
        return Result.success(response, "景点更新成功");
    }

    /**
     * 删除景点
     * DELETE /api/admin/attraction/{attractionId}
     */
    @DeleteMapping("/attraction/{attractionId}")
    public Result<Void> deleteAttraction(@PathVariable("attractionId") Long attractionId) {
        adminService.deleteAttraction(attractionId);
        return Result.success("景点删除成功");
    }

    // ==================== 4.2 城市数据管理 ====================

    /**
     * 分页查询城市列表（支持关键词搜索）
     * GET /api/admin/city/list
     */
    @GetMapping("/city/list")
    public Result<IPage<CityResponse>> listCities(AdminCityQueryRequest request) {
        IPage<CityResponse> page = adminService.listCities(request);
        return Result.success(page);
    }

    /**
     * 新增城市
     * POST /api/admin/city
     */
    @PostMapping("/city")
    public Result<CityResponse> createCity(@RequestBody CitySaveRequest request) {
        CityResponse response = adminService.createCity(request);
        return Result.success(response, "城市新增成功");
    }

    /**
     * 编辑城市
     * PUT /api/admin/city/{cityId}
     */
    @PutMapping("/city/{cityId}")
    public Result<CityResponse> updateCity(
            @PathVariable("cityId") Long cityId,
            @RequestBody CitySaveRequest request) {
        CityResponse response = adminService.updateCity(cityId, request);
        return Result.success(response, "城市更新成功");
    }

    /**
     * 删除城市
     * DELETE /api/admin/city/{cityId}
     */
    @DeleteMapping("/city/{cityId}")
    public Result<Void> deleteCity(@PathVariable("cityId") Long cityId) {
        adminService.deleteCity(cityId);
        return Result.success("城市删除成功");
    }

    // ==================== 4.3 用户管理 ====================

    /**
     * 分页查询用户列表（支持关键词和状态筛选）
     * GET /api/admin/user/list
     */
    @GetMapping("/user/list")
    public Result<IPage<AdminUserResponse>> listUsers(AdminUserQueryRequest request) {
        IPage<AdminUserResponse> page = adminService.listUsers(request);
        return Result.success(page);
    }

    /**
     * 启用或禁用用户
     * PUT /api/admin/user/{userId}/status?status=0|1
     */
    @PutMapping("/user/{userId}/status")
    public Result<Void> updateUserStatus(
            @PathVariable("userId") Long userId,
            @RequestParam("status") Integer status) {
        adminService.updateUserStatus(userId, status);
        return Result.success(status == 1 ? "用户已启用" : "用户已禁用");
    }

    /**
     * 查询用户行为统计（评论数、收藏数等）
     * GET /api/admin/user/{userId}/stats
     */
    @GetMapping("/user/{userId}/stats")
    public Result<AdminUserResponse> getUserStats(@PathVariable("userId") Long userId) {
        AdminUserResponse response = adminService.getUserStats(userId);
        return Result.success(response);
    }

    // ==================== 4.4 评论审核 ====================

    /**
     * 分页查询全站评论（支持按景点/用户/关键词筛选）
     * GET /api/admin/comment/list
     */
    @GetMapping("/comment/list")
    public Result<IPage<AdminCommentResponse>> listComments(AdminCommentQueryRequest request) {
        IPage<AdminCommentResponse> page = adminService.listComments(request);
        return Result.success(page);
    }

    /**
     * 管理员删除评论
     * DELETE /api/admin/comment/{commentId}
     */
    @DeleteMapping("/comment/{commentId}")
    public Result<Void> deleteComment(@PathVariable("commentId") Long commentId) {
        adminService.deleteComment(commentId);
        return Result.success("评论已删除");
    }

    // ==================== 4.5 数据统计 ====================

    /**
     * 获取数据统计（基础指标 + 热门排行 + 近7天趋势）
     * GET /api/admin/statistics
     */
    @GetMapping("/statistics")
    public Result<AdminStatisticsResponse> getStatistics() {
        AdminStatisticsResponse response = adminService.getStatistics();
        return Result.success(response);
    }

    // ==================== 4.6 轮播图管理 ====================

    /**
     * 获取全部轮播图列表（含禁用）
     * GET /api/admin/banner/list
     */
    @GetMapping("/banner/list")
    public Result<java.util.List<BannerResponse>> getAllBanners() {
        return Result.success(adminService.getAllBanners());
    }

    /**
     * 新增轮播图
     * POST /api/admin/banner
     */
    @PostMapping("/banner")
    public Result<BannerResponse> createBanner(@RequestBody BannerSaveRequest request) {
        BannerResponse response = adminService.createBanner(request);
        return Result.success(response, "轮播图新增成功");
    }

    /**
     * 编辑轮播图
     * PUT /api/admin/banner/{bannerId}
     */
    @PutMapping("/banner/{bannerId}")
    public Result<BannerResponse> updateBanner(
            @PathVariable("bannerId") Long bannerId,
            @RequestBody BannerSaveRequest request) {
        BannerResponse response = adminService.updateBanner(bannerId, request);
        return Result.success(response, "轮播图更新成功");
    }

    /**
     * 删除轮播图
     * DELETE /api/admin/banner/{bannerId}
     */
    @DeleteMapping("/banner/{bannerId}")
    public Result<Void> deleteBanner(@PathVariable("bannerId") Long bannerId) {
        adminService.deleteBanner(bannerId);
        return Result.success("轮播图删除成功");
    }

    /**
     * 修改轮播图状态（启用/禁用）
     * PUT /api/admin/banner/{bannerId}/status?status=0|1
     */
    @PutMapping("/banner/{bannerId}/status")
    public Result<Void> updateBannerStatus(
            @PathVariable("bannerId") Long bannerId,
            @RequestParam("status") Integer status) {
        adminService.updateBannerStatus(bannerId, status);
        return Result.success(status == 1 ? "轮播图已启用" : "轮播图已禁用");
    }
}
