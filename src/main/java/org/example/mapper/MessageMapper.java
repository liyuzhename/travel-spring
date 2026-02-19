package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.example.dto.ConversationResponse;
import org.example.dto.MessageResponse;
import org.example.entity.Message;

import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    /**
     * 分页查询两人之间的消息记录（按时间升序）
     */
    @Select("SELECT m.id, m.sender_id, m.receiver_id, m.content, m.is_read, m.created_time, " +
            "su.nickname as sender_nickname, su.avatar as sender_avatar, " +
            "ru.nickname as receiver_nickname, ru.avatar as receiver_avatar " +
            "FROM messages m " +
            "LEFT JOIN users su ON m.sender_id = su.id " +
            "LEFT JOIN users ru ON m.receiver_id = ru.id " +
            "WHERE (m.sender_id = #{userId} AND m.receiver_id = #{otherId}) " +
            "   OR (m.sender_id = #{otherId} AND m.receiver_id = #{userId}) " +
            "ORDER BY m.created_time ASC")
    IPage<MessageResponse> selectConversationMessages(
            Page<MessageResponse> page,
            @Param("userId") Long userId,
            @Param("otherId") Long otherId);

    /**
     * 查询当前用户的会话列表（每个对方只取最新一条）
     */
    @Select("SELECT " +
            "  CASE WHEN m.sender_id = #{userId} THEN m.receiver_id ELSE m.sender_id END AS other_user_id, " +
            "  u.nickname AS other_user_nickname, " +
            "  u.avatar AS other_user_avatar, " +
            "  m.content AS last_message, " +
            "  m.created_time AS last_message_time, " +
            "  SUM(CASE WHEN m.receiver_id = #{userId} AND m.is_read = 0 THEN 1 ELSE 0 END) AS unread_count " +
            "FROM messages m " +
            "JOIN users u ON u.id = CASE WHEN m.sender_id = #{userId} THEN m.receiver_id ELSE m.sender_id END " +
            "WHERE m.sender_id = #{userId} OR m.receiver_id = #{userId} " +
            "GROUP BY other_user_id, other_user_nickname, other_user_avatar, last_message, last_message_time " +
            "HAVING m.created_time = MAX(m.created_time) " +
            "ORDER BY last_message_time DESC")
    List<ConversationResponse> selectConversationList(@Param("userId") Long userId);

    /**
     * 将某会话中对方发给自己的未读消息标记为已读
     */
    @Update("UPDATE messages SET is_read = 1 " +
            "WHERE sender_id = #{otherId} AND receiver_id = #{userId} AND is_read = 0")
    int markAsRead(@Param("userId") Long userId, @Param("otherId") Long otherId);
}
