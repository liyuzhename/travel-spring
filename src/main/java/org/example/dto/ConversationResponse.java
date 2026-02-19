package org.example.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 会话摘要（会话列表中每一条记录）
 */
@Data
public class ConversationResponse {

    /** 对方用户ID */
    private Long otherUserId;

    private String otherUserNickname;

    private String otherUserAvatar;

    /** 最新一条消息内容 */
    private String lastMessage;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastMessageTime;

    /** 未读消息数 */
    private Integer unreadCount;
}
