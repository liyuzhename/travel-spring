package org.example.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户偏好实体类
 */
@Data
@TableName("user_preferences")
public class UserPreference {
    
    /**
     * 偏好ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 偏好类型（如：attraction_tag）
     */
    private String preferenceType;
    
    /**
     * 偏好值（如：爬山、风景、美食等）
     */
    private String preferenceValue;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
}
