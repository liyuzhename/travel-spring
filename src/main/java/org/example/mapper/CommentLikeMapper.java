package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.entity.CommentLike;

import java.util.Collection;
import java.util.Set;

@Mapper
public interface CommentLikeMapper extends BaseMapper<CommentLike> {

    /**
     * 批量查询用户已点赞的评论ID集合
     */
    @Select("<script>" +
            "SELECT comment_id FROM comment_likes " +
            "WHERE user_id = #{userId} " +
            "AND comment_id IN " +
            "<foreach item='id' collection='commentIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    Set<Long> selectLikedCommentIds(@Param("userId") Long userId,
                                    @Param("commentIds") Collection<Long> commentIds);
}
