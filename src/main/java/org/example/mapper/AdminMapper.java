package org.example.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.dto.AdminCommentResponse;
import org.example.dto.AdminUserResponse;

/**
 * 后台管理专用 Mapper
 */
@Mapper
public interface AdminMapper {

    // ==================== 基础统计 ====================

    @Select("SELECT COUNT(*) FROM users WHERE deleted = 0")
    Long countTotalUsers();

    @Select("SELECT COUNT(*) FROM attractions WHERE deleted = 0")
    Long countTotalAttractions();

    @Select("SELECT COUNT(*) FROM comments WHERE deleted = 0")
    Long countTotalComments();

    @Select("SELECT COUNT(*) FROM favorites")
    Long countTotalFavorites();

    // ==================== 时间维度统计 ====================

    @Select("SELECT COUNT(*) FROM users WHERE deleted = 0 AND DATE(created_time) = #{date}")
    Long countNewUsersByDate(@Param("date") String date);

    @Select("SELECT COUNT(*) FROM comments WHERE deleted = 0 AND DATE(created_time) = #{date}")
    Long countNewCommentsByDate(@Param("date") String date);

    @Select("SELECT COUNT(*) FROM favorites WHERE DATE(created_time) = #{date}")
    Long countNewFavoritesByDate(@Param("date") String date);

    // ==================== 用户管理（分页） ====================

    /**
     * 分页查询用户列表，含评论数和收藏数，支持关键词和状态筛选
     */
    @Select("<script>" +
            "SELECT u.id, u.username, u.nickname, u.avatar, u.email, u.phone, u.gender, u.status, u.created_time, " +
            "(SELECT COUNT(*) FROM comments c WHERE c.user_id = u.id AND c.deleted = 0) AS comment_count, " +
            "(SELECT COUNT(*) FROM favorites f WHERE f.user_id = u.id) AS favorite_count " +
            "FROM users u " +
            "WHERE u.deleted = 0 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (u.username LIKE CONCAT('%', #{keyword}, '%') " +
            "OR u.nickname LIKE CONCAT('%', #{keyword}, '%') " +
            "OR u.email LIKE CONCAT('%', #{keyword}, '%') " +
            "OR u.phone LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='status != null'>" +
            "AND u.status = #{status} " +
            "</if>" +
            "ORDER BY u.created_time DESC" +
            "</script>")
    IPage<AdminUserResponse> selectAdminUserPage(Page<AdminUserResponse> page,
                                                 @Param("keyword") String keyword,
                                                 @Param("status") Integer status);

    /**
     * 查询单个用户详情（含评论数和收藏数）
     */
    @Select("SELECT u.id, u.username, u.nickname, u.avatar, u.email, u.phone, u.gender, u.status, u.created_time, " +
            "(SELECT COUNT(*) FROM comments c WHERE c.user_id = u.id AND c.deleted = 0) AS comment_count, " +
            "(SELECT COUNT(*) FROM favorites f WHERE f.user_id = u.id) AS favorite_count " +
            "FROM users u " +
            "WHERE u.id = #{userId} AND u.deleted = 0")
    AdminUserResponse selectUserWithStats(@Param("userId") Long userId);

    // ==================== 评论审核（分页） ====================

    /**
     * 分页查询全站评论，含用户昵称/头像、景点名称，支持多条件筛选
     */
    @Select("<script>" +
            "SELECT c.id, c.user_id, c.attraction_id, c.content, c.parent_id, c.likes, c.created_time, " +
            "u.nickname AS user_nickname, u.avatar AS user_avatar, " +
            "a.name AS attraction_name " +
            "FROM comments c " +
            "LEFT JOIN users u ON c.user_id = u.id AND u.deleted = 0 " +
            "LEFT JOIN attractions a ON c.attraction_id = a.id AND a.deleted = 0 " +
            "WHERE c.deleted = 0 " +
            "<if test='attractionId != null'>" +
            "AND c.attraction_id = #{attractionId} " +
            "</if>" +
            "<if test='userId != null'>" +
            "AND c.user_id = #{userId} " +
            "</if>" +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND c.content LIKE CONCAT('%', #{keyword}, '%') " +
            "</if>" +
            "ORDER BY c.created_time DESC" +
            "</script>")
    IPage<AdminCommentResponse> selectAdminCommentPage(Page<AdminCommentResponse> page,
                                                       @Param("attractionId") Long attractionId,
                                                       @Param("userId") Long userId,
                                                       @Param("keyword") String keyword);

}
