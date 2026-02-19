package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.ConversationResponse;
import org.example.dto.MessageRequest;
import org.example.dto.MessageResponse;
import org.example.entity.Message;
import org.example.entity.User;
import org.example.exception.BusinessException;
import org.example.mapper.MessageMapper;
import org.example.mapper.UserMapper;
import org.example.service.MessageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {

    private final MessageMapper messageMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public MessageResponse sendMessage(Long senderId, MessageRequest request) {
        log.info("用户{}向用户{}发送私信", senderId, request.getReceiverId());

        User sender = userMapper.selectById(senderId);
        if (sender == null) {
            throw new BusinessException("发送者不存在");
        }
        User receiver = userMapper.selectById(request.getReceiverId());
        if (receiver == null) {
            throw new BusinessException("接收者不存在");
        }
        if (senderId.equals(request.getReceiverId())) {
            throw new BusinessException("不能给自己发送私信");
        }

        Message message = new Message();
        message.setSenderId(senderId);
        message.setReceiverId(request.getReceiverId());
        message.setContent(request.getContent());
        message.setIsRead(0);
        messageMapper.insert(message);

        log.info("私信发送成功，消息ID: {}", message.getId());

        MessageResponse response = new MessageResponse();
        response.setId(message.getId());
        response.setSenderId(senderId);
        response.setSenderNickname(sender.getNickname());
        response.setSenderAvatar(sender.getAvatar());
        response.setReceiverId(request.getReceiverId());
        response.setReceiverNickname(receiver.getNickname());
        response.setReceiverAvatar(receiver.getAvatar());
        response.setContent(message.getContent());
        response.setIsRead(message.getIsRead());
        response.setCreatedTime(message.getCreatedTime());
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public IPage<MessageResponse> getConversationMessages(Long userId, Long otherId, int page, int size) {
        log.info("查询用户{}与用户{}的消息记录，page: {}, size: {}", userId, otherId, page, size);

        if (userMapper.selectById(userId) == null) {
            throw new BusinessException("用户不存在");
        }
        if (userMapper.selectById(otherId) == null) {
            throw new BusinessException("对方用户不存在");
        }

        // 标记已读
        messageMapper.markAsRead(userId, otherId);

        Page<MessageResponse> pageParam = new Page<>(page, size);
        return messageMapper.selectConversationMessages(pageParam, userId, otherId);
    }

    @Override
    public List<ConversationResponse> getConversationList(Long userId) {
        log.info("查询用户{}的会话列表", userId);

        if (userMapper.selectById(userId) == null) {
            throw new BusinessException("用户不存在");
        }
        return messageMapper.selectConversationList(userId);
    }

    @Override
    public int getUnreadCount(Long userId) {
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, userId)
                .eq(Message::getIsRead, 0);
        return Math.toIntExact(messageMapper.selectCount(wrapper));
    }
}
