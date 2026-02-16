package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.UserPreferenceRequest;
import org.example.dto.UserPreferenceResponse;
import org.example.entity.UserPreference;
import org.example.exception.BusinessException;
import org.example.mapper.UserMapper;
import org.example.mapper.UserPreferenceMapper;
import org.example.service.UserPreferenceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户偏好服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserPreferenceServiceImpl implements UserPreferenceService {
    
    private final UserPreferenceMapper userPreferenceMapper;
    private final UserMapper userMapper;
    
    @Override
    public UserPreferenceResponse getUserPreferences(Long userId) {
        log.info("获取用户偏好，用户ID: {}", userId);
        
        // 1. 检查用户是否存在
        if (userMapper.selectById(userId) == null) {
            log.warn("用户不存在，用户ID: {}", userId);
            throw new BusinessException("用户不存在");
        }
        
        // 2. 查询用户偏好
        LambdaQueryWrapper<UserPreference> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPreference::getUserId, userId)
                .eq(UserPreference::getPreferenceType, "attraction_tag")
                .orderByAsc(UserPreference::getId);
        
        List<UserPreference> preferences = userPreferenceMapper.selectList(wrapper);
        
        // 3. 构建响应
        UserPreferenceResponse response = new UserPreferenceResponse();
        response.setPreferenceType("attraction_tag");
        response.setPreferenceValues(
            preferences.stream()
                .map(UserPreference::getPreferenceValue)
                .collect(Collectors.toList())
        );
        
        log.info("获取用户偏好成功，用户ID: {}, 偏好数量: {}", userId, preferences.size());
        return response;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserPreferenceResponse setUserPreferences(Long userId, UserPreferenceRequest request) {
        log.info("设置用户偏好，用户ID: {}, 偏好数量: {}", userId, request.getPreferenceValues().size());
        
        // 1. 检查用户是否存在
        if (userMapper.selectById(userId) == null) {
            log.warn("用户不存在，用户ID: {}", userId);
            throw new BusinessException("用户不存在");
        }
        
        // 2. 删除用户旧的偏好（覆盖式更新）
        LambdaQueryWrapper<UserPreference> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(UserPreference::getUserId, userId)
                .eq(UserPreference::getPreferenceType, request.getPreferenceType());
        userPreferenceMapper.delete(deleteWrapper);
        
        // 3. 插入新的偏好
        for (String value : request.getPreferenceValues()) {
            UserPreference preference = new UserPreference();
            preference.setUserId(userId);
            preference.setPreferenceType(request.getPreferenceType());
            preference.setPreferenceValue(value);
            userPreferenceMapper.insert(preference);
        }
        
        log.info("设置用户偏好成功，用户ID: {}", userId);
        
        // 4. 返回最新的偏好
        return getUserPreferences(userId);
    }
    
    @Override
    public boolean hasPreferences(Long userId) {
        LambdaQueryWrapper<UserPreference> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPreference::getUserId, userId)
                .eq(UserPreference::getPreferenceType, "attraction_tag");
        return userPreferenceMapper.selectCount(wrapper) > 0;
    }
}
