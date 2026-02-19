package org.example.dto;

import lombok.Data;

/**
 * 后台管理 - 用户列表查询请求DTO
 */
@Data
public class AdminUserQueryRequest {

    /**
     * 关键词（匹配用户名/昵称/邮箱/手机号）
     */
    private String keyword;

    /**
     * 用户状态筛选：0-禁用，1-正常，null-全部
     */
    private Integer status;

    /**
     * 当前页（默认第1页）
     */
    private Integer page = 1;

    /**
     * 每页条数（默认10条）
     */
    private Integer size = 10;
}
