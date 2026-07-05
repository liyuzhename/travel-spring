package org.example.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.dto.*;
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
    
    /**
     * 获取用户信息响应（不含敏感信息）
     * @param userId 用户ID
     * @return 用户信息响应
     */
    UserInfoResponse getUserInfo(Long userId);
    
    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param request 更新请求
     * @return 更新后的用户信息
     */
    UserInfoResponse updateUserInfo(Long userId, UserUpdateRequest request);

    /**
     * 搜索用户（按用户名或昵称模糊匹配，用于私信时选择联系人）
     * @param keyword 搜索关键词
     * @param currentUserId 当前用户ID（排除自身）
     * @param page 页码
     * @param size 每页数量
     * @return 用户信息分页结果
     */
    IPage<UserInfoResponse> searchUsers(String keyword, Long currentUserId, int page, int size);

    /**
     * 忘记密码-发送验证码到注册邮箱
     * @param request 包含用户名
     */
    void sendResetCode(SendCodeRequest request);

    /**
     * 忘记密码-使用验证码重置密码
     * @param request 包含邮箱、验证码、新密码
     */
    void resetPasswordByCode(ForgetPasswordRequest request);
}
