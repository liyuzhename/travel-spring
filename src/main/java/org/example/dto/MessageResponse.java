package org.example.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessageResponse {

    private Long id;

    private Long senderId;

    private String senderNickname;

    private String senderAvatar;

    private Long receiverId;

    private String receiverNickname;

    private String receiverAvatar;

    private String content;

    private Integer isRead;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;
}
