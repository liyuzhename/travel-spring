package org.example.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 后台管理 - 用户列表响应DTO（含行为统计）
 */
@Data
public class AdminUserResponse {

    private Long id;

    private String username;

    private String nickname;

    private String avatar;

    private String email;

    private String phone;

    /**
     * 性别：0-未知，1-男，2-女
     */
    private Integer gender;

    /**
     * 状态：0-禁用，1-正常
     */
    private Integer status;

    private LocalDateTime createdTime;

    /**
     * 该用户的评论总数
     */
    private Integer commentCount;

    /**
     * 该用户的收藏总数
     */
    private Integer favoriteCount;
}
