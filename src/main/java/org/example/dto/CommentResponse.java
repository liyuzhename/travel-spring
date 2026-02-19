package org.example.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentResponse {

    private Long id;

    private Long userId;

    private String userNickname;

    private String userAvatar;

    private Long attractionId;

    private String content;

    private Long parentId;

    private Integer likes;

    private Boolean isLiked;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdTime;

    /** 子评论列表（回复列表） */
    private List<CommentResponse> replies;
}
