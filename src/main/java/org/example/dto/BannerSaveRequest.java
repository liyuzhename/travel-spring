package org.example.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 轮播图新增/编辑请求DTO
 */
@Data
public class BannerSaveRequest {

    /**
     * 标题（必填）
     */
    @NotBlank(message = "标题不能为空")
    private String title;

    /**
     * 图片URL（必填）
     */
    @NotBlank(message = "图片URL不能为空")
    private String imageUrl;

    /**
     * 点击跳转链接（可为空）
     */
    private String linkUrl;

    /**
     * 关联景点ID（可为空）
     */
    private Long attractionId;

    /**
     * 排序权重（值越大越靠前，默认0）
     */
    private Integer sortOrder = 0;

    /**
     * 状态：0-禁用，1-启用（默认启用）
     */
    private Integer status = 1;
}
