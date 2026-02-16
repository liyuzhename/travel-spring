package org.example.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 用户偏好设置请求DTO
 */
@Data
public class UserPreferenceRequest {
    
    /**
     * 偏好类型（默认为：attraction_tag 景点标签）
     */
    private String preferenceType = "attraction_tag";
    
    /**
     * 偏好值列表（如：["爬山", "风景", "美食"]）
     */
    @NotEmpty(message = "偏好标签不能为空")
    @Size(min = 1, max = 20, message = "偏好标签数量必须在1-20个之间")
    private List<String> preferenceValues;
}
