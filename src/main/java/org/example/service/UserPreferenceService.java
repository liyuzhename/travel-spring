package org.example.service;

import org.example.dto.UserPreferenceRequest;
import org.example.dto.UserPreferenceResponse;

/**
 * 用户偏好服务接口
 */
public interface UserPreferenceService {
    
    /**
     * 获取用户偏好
     * @param userId 用户ID
     * @return 用户偏好响应
     */
    UserPreferenceResponse getUserPreferences(Long userId);
    
    /**
     * 设置用户偏好（覆盖式更新）
     * @param userId 用户ID
     * @param request 偏好请求
     * @return 更新后的用户偏好
     */
    UserPreferenceResponse setUserPreferences(Long userId, UserPreferenceRequest request);
    
    /**
     * 检查用户是否已设置偏好
     * @param userId 用户ID
     * @return true-已设置，false-未设置
     */
    boolean hasPreferences(Long userId);
}
