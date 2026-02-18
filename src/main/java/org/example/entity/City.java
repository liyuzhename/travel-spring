package org.example.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 城市实体类
 */
@Data
@TableName("cities")
public class City {
    
    /**
     * 城市ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 城市名称
     */
    private String cityName;
    
    /**
     * 省份
     */
    private String province;
    
    /**
     * 城市描述
     */
    private String description;
    
    /**
     * 城市封面图
     */
    private String coverImage;
    
    /**
     * 热度分数
     */
    private Integer hotScore;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    
    /**
     * 逻辑删除：0-未删除，1-已删除
     */
    @TableLogic
    private Integer deleted;
}
