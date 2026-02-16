package org.example.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 收藏请求DTO
 */
@Data
public class FavoriteRequest {
    
    /**
     * 景点ID
     */
    @NotNull(message = "景点ID不能为空")
    private Long attractionId;
}
