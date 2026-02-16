package org.example.dto;

import lombok.Data;

import java.util.List;

/**
 * 用户偏好响应DTO
 */
@Data
public class UserPreferenceResponse {
    
    /**
     * 偏好类型
     */
    private String preferenceType;
    
    /**
     * 偏好值列表
     */
    private List<String> preferenceValues;
}
