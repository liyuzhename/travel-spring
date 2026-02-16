package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.dto.UserPreferenceRequest;
import org.example.dto.UserPreferenceResponse;
import org.example.service.UserPreferenceService;
import org.springframework.web.bind.annotation.*;

/**
 * 用户偏好控制器
 */
@RestController
@RequestMapping("/api/user/preference")
@RequiredArgsConstructor
public class UserPreferenceController {
    
    private final UserPreferenceService userPreferenceService;
    
    /**
     * 获取用户偏好
     * 这里暂时通过路径参数传递userId，后续可以通过JWT拦截器自动获取
     */
    @GetMapping("/{userId}")
    public Result<UserPreferenceResponse> getUserPreferences(@PathVariable Long userId) {
        UserPreferenceResponse response = userPreferenceService.getUserPreferences(userId);
        return Result.success(response);
    }
    
    /**
     * 设置用户偏好（覆盖式更新）
     * 这里暂时通过路径参数传递userId，后续可以通过JWT拦截器自动获取
     */
    @PostMapping("/{userId}")
    public Result<UserPreferenceResponse> setUserPreferences(
            @PathVariable Long userId,
            @Valid @RequestBody UserPreferenceRequest request) {
        UserPreferenceResponse response = userPreferenceService.setUserPreferences(userId, request);
        return Result.success(response, "设置偏好成功");
    }
    
    /**
     * 检查用户是否已设置偏好
     */
    @GetMapping("/{userId}/exists")
    public Result<Boolean> hasPreferences(@PathVariable Long userId) {
        boolean exists = userPreferenceService.hasPreferences(userId);
        return Result.success(exists);
    }
}
