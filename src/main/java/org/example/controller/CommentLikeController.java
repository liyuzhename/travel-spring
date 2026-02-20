package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.service.CommentLikeService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comment-like")
@RequiredArgsConstructor
public class CommentLikeController {

    private final CommentLikeService commentLikeService;

    /**
     * 点赞/取消点赞评论（切换）
     * POST /api/comment-like/{userId}/{commentId}
     * @return true=点赞成功, false=已取消点赞
     */
    @PostMapping("/{userId}/{commentId}")
    public Result<Boolean> toggleLike(
            @PathVariable("userId") Long userId,
            @PathVariable("commentId") Long commentId) {
        boolean liked = commentLikeService.toggleLike(userId, commentId);
        String message = liked ? "点赞成功" : "已取消点赞";
        return Result.success(liked, message);
    }

    /**
     * 查询是否已点赞
     * GET /api/comment-like/{userId}/{commentId}/check
     */
    @GetMapping("/{userId}/{commentId}/check")
    public Result<Boolean> isLiked(
            @PathVariable("userId") Long userId,
            @PathVariable("commentId") Long commentId) {
        return Result.success(commentLikeService.isLiked(userId, commentId));
    }
}
