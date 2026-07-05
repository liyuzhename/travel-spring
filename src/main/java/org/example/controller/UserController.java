package org.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.dto.*;
import org.example.entity.User;
import org.example.service.UserService;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody UserRegisterRequest request) {
        User user = userService.register(request);
        return Result.success(user);
    }
    
    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<UserLoginResponse> login(@Valid @RequestBody UserLoginRequest request) {
        UserLoginResponse response = userService.login(request);
        return Result.success(response);
    }
    
    /**
     * 获取用户信息（需要登录）
     * 这里暂时通过路径参数传递userId，后续可以通过JWT拦截器自动获取
     */
    @GetMapping("/info/{userId}")
    public Result<UserInfoResponse> getUserInfo(@PathVariable("userId") Long userId) {
        UserInfoResponse response = userService.getUserInfo(userId);
        return Result.success(response);
    }
    
    /**
     * 更新用户信息（需要登录）
     * 这里暂时通过路径参数传递userId，后续可以通过JWT拦截器自动获取
     */
    @PutMapping("/info/{userId}")
    public Result<UserInfoResponse> updateUserInfo(
            @PathVariable("userId") Long userId,
            @Valid @RequestBody UserUpdateRequest request) {
        UserInfoResponse response = userService.updateUserInfo(userId, request);
        return Result.success(response, "更新个人信息成功");
    }
    
    /**
     * 搜索用户（按用户名或昵称模糊匹配，用于私信时选择联系人）
     * GET /api/user/search?keyword=xxx&currentUserId=1&page=1&size=10
     */
    @GetMapping("/search")
    public Result<IPage<UserInfoResponse>> searchUsers(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "currentUserId", required = false) Long currentUserId,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @RequestParam(value = "size", defaultValue = "10") int size) {
        IPage<UserInfoResponse> result = userService.searchUsers(keyword, currentUserId, page, size);
        return Result.success(result);
    }

    /**
     * 退出登录（前端清除Token即可，后端无需处理）
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("退出登录成功");
    }

    /**
     * 忘记密码-发送验证码到注册邮箱
     * POST /api/user/forget-password/send-code
     */
    @PostMapping("/forget-password/send-code")
    public Result<Void> sendResetCode(@Valid @RequestBody SendCodeRequest request) {
        userService.sendResetCode(request);
        return Result.success("验证码已发送到您的注册邮箱，请在5分钟内使用");
    }

    /**
     * 忘记密码-验证码校验并重置密码
     * POST /api/user/forget-password
     */
    @PostMapping("/forget-password")
    public Result<Void> forgetPassword(@Valid @RequestBody ForgetPasswordRequest request) {
        userService.resetPasswordByCode(request);
        return Result.success("密码重置成功，请重新登录");
    }
}
