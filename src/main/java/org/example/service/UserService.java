package org.example.service;

import org.example.dto.UserLoginRequest;
import org.example.dto.UserLoginResponse;
import org.example.dto.UserRegisterRequest;
import org.example.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 用户注册
     * @param request 注册请求
     * @return 注册成功的用户信息
     */
    User register(UserRegisterRequest request);
    
    /**
     * 用户登录
     * @param request 登录请求
     * @return 登录响应（包含Token）
     */
    UserLoginResponse login(UserLoginRequest request);
    
    /**
     * 根据ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    User getUserById(Long userId);
    
    /**
     * 根据用户名获取用户信息
     * @param username 用户名
     * @return 用户信息
     */
    User getUserByUsername(String username);
}
