package org.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.dto.FootprintRequest;
import org.example.dto.FootprintResponse;
import org.example.service.FootprintService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/footprint")
@RequiredArgsConstructor
public class FootprintController {

    private final FootprintService footprintService;

    /**
     * 添加足迹
     * POST /api/footprint/{userId}
     */
    @PostMapping("/{userId}")
    public Result<FootprintResponse> addFootprint(
            @PathVariable Long userId,
            @Valid @RequestBody FootprintRequest request) {
        FootprintResponse response = footprintService.addFootprint(userId, request);
        return Result.success(response, "足迹添加成功");
    }

    /**
     * 删除足迹
     * DELETE /api/footprint/{userId}/{footprintId}
     */
    @DeleteMapping("/{userId}/{footprintId}")
    public Result<Void> deleteFootprint(
            @PathVariable Long userId,
            @PathVariable Long footprintId) {
        footprintService.deleteFootprint(userId, footprintId);
        return Result.success("足迹删除成功");
    }

    /**
     * 查询本人足迹列表（含私密）
     * GET /api/footprint/{userId}/my?page=1&size=10
     */
    @GetMapping("/{userId}/my")
    public Result<IPage<FootprintResponse>> getMyFootprints(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        IPage<FootprintResponse> result = footprintService.getMyFootprints(userId, page, size);
        return Result.success(result);
    }

    /**
     * 查询某用户的公开足迹（他人可见）
     * GET /api/footprint/public/{targetUserId}?page=1&size=10
     */
    @GetMapping("/public/{targetUserId}")
    public Result<IPage<FootprintResponse>> getPublicFootprints(
            @PathVariable Long targetUserId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        IPage<FootprintResponse> result = footprintService.getPublicFootprints(targetUserId, page, size);
        return Result.success(result);
    }
}
