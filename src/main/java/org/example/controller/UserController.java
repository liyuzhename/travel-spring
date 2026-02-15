package org.example.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.dto.UserLoginRequest;
import org.example.dto.UserLoginResponse;
import org.example.dto.UserRegisterRequest;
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
     * 获取当前用户信息（需要登录）
     * 这里暂时通过请求头传递userId，后续可以通过JWT拦截器自动获取
     */
    @GetMapping("/info/{userId}")
    public Result<User> getUserInfo(@PathVariable Long userId) {
        User user = userService.getUserById(userId);
        return Result.success(user);
    }
    
    /**
     * 退出登录（前端清除Token即可，后端无需处理）
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success("退出登录成功");
    }
}
