package org.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.dto.ConversationResponse;
import org.example.dto.MessageRequest;
import org.example.dto.MessageResponse;
import org.example.service.MessageService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/message")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    /**
     * 发送私信
     * POST /api/message/{senderId}
     */
    @PostMapping("/{senderId}")
    public Result<MessageResponse> sendMessage(
            @PathVariable("senderId") Long senderId,
            @Valid @RequestBody MessageRequest request) {
        MessageResponse response = messageService.sendMessage(senderId, request);
        return Result.success(response, "发送成功");
    }

    /**
     * 获取与某用户的消息记录（分页），自动标记已读
     * GET /api/message/{userId}/conversation/{otherId}?page=1&size=20
     */
    @GetMapping("/{userId}/conversation/{otherId}")
    public Result<IPage<MessageResponse>> getConversationMessages(
            @PathVariable("userId") Long userId,
            @PathVariable("otherId") Long otherId,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {
        IPage<MessageResponse> result = messageService.getConversationMessages(userId, otherId, page, size);
        return Result.success(result);
    }

    /**
     * 获取当前用户的会话列表
     * GET /api/message/{userId}/conversations
     */
    @GetMapping("/{userId}/conversations")
    public Result<List<ConversationResponse>> getConversationList(@PathVariable("userId") Long userId) {
        List<ConversationResponse> result = messageService.getConversationList(userId);
        return Result.success(result);
    }

    /**
     * 获取未读消息总数
     * GET /api/message/{userId}/unread/count
     */
    @GetMapping("/{userId}/unread/count")
    public Result<Integer> getUnreadCount(@PathVariable("userId") Long userId) {
        int count = messageService.getUnreadCount(userId);
        return Result.success(count);
    }
}
