package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.dto.CommentResponse;
import org.example.entity.Comment;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    /**
     * 分页查询景点的一级评论（含用户信息）
     */
    @Select("SELECT c.id, c.user_id, c.attraction_id, c.content, c.parent_id, c.likes, c.created_time, " +
            "u.nickname as user_nickname, u.avatar as user_avatar " +
            "FROM comments c " +
            "LEFT JOIN users u ON c.user_id = u.id " +
            "WHERE c.attraction_id = #{attractionId} " +
            "AND c.parent_id = 0 " +
            "AND c.deleted = 0 " +
            "ORDER BY ${sortField} DESC")
    IPage<CommentResponse> selectTopCommentsByAttractionId(
            Page<CommentResponse> page,
            @Param("attractionId") Long attractionId,
            @Param("sortField") String sortField);

    /**
     * 查询某评论的所有子回复（含用户信息）
     */
    @Select("SELECT c.id, c.user_id, c.attraction_id, c.content, c.parent_id, c.likes, c.created_time, " +
            "u.nickname as user_nickname, u.avatar as user_avatar " +
            "FROM comments c " +
            "LEFT JOIN users u ON c.user_id = u.id " +
            "WHERE c.parent_id = #{parentId} " +
            "AND c.deleted = 0 " +
            "ORDER BY c.created_time ASC")
    List<CommentResponse> selectRepliesByParentId(@Param("parentId") Long parentId);
}
