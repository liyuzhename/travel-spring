package org.example.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台管理 - 评论列表响应DTO（含用户和景点信息）
 */
@Data
public class AdminCommentResponse {

    private Long id;

    private Long userId;

    private String userNickname;

    private String userAvatar;

    private Long attractionId;

    private String attractionName;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 父评论ID（0表示一级评论）
     */
    private Long parentId;

    /**
     * 点赞数
     */
    private Integer likes;

    private LocalDateTime createdTime;
}
