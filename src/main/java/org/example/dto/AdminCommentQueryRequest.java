package org.example.dto;

import lombok.Data;

/**
 * 后台管理 - 评论列表查询请求DTO
 */
@Data
public class AdminCommentQueryRequest {

    /**
     * 按景点ID筛选（可选）
     */
    private Long attractionId;

    /**
     * 按用户ID筛选（可选）
     */
    private Long userId;

    /**
     * 内容关键词搜索（可选）
     */
    private String keyword;

    /**
     * 当前页（默认第1页）
     */
    private Integer page = 1;

    /**
     * 每页条数（默认10条）
     */
    private Integer size = 10;
}
