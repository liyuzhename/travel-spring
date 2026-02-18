package org.example.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 景点实体类
 */
@Data
@TableName("attractions")
public class Attraction {
    
    /**
     * 景点ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 所属城市ID
     */
    private Long cityId;
    
    /**
     * 景点名称
     */
    private String name;
    
    /**
     * 景点描述
     */
    private String description;
    
    /**
     * 景点图片列表（JSON数组）
     */
    private String images;
    
    /**
     * 景点标签（JSON数组）
     */
    private String tags;
    
    /**
     * 评分（0-5分）
     */
    private BigDecimal rating;
    
    /**
     * 详细地址
     */
    private String address;
    
    /**
     * 开放时间
     */
    private String openingHours;
    
    /**
     * 门票价格
     */
    private String ticketPrice;
    
    /**
     * 浏览次数
     */
    private Integer viewCount;
    
    /**
     * 收藏次数
     */
    private Integer collectCount;
    
    /**
     * 评论次数
     */
    private Integer commentCount;
    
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
