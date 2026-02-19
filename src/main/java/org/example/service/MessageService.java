package org.example.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.dto.ConversationResponse;
import org.example.dto.MessageRequest;
import org.example.dto.MessageResponse;

import java.util.List;

public interface MessageService {

    /** 发送私信 */
    MessageResponse sendMessage(Long senderId, MessageRequest request);

    /** 获取与某用户的消息记录（分页），同时标记为已读 */
    IPage<MessageResponse> getConversationMessages(Long userId, Long otherId, int page, int size);

    /** 获取当前用户的会话列表 */
    List<ConversationResponse> getConversationList(Long userId);

    /** 获取未读消息总数 */
    int getUnreadCount(Long userId);
}
