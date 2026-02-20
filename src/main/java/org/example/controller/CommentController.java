package org.example.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.common.Result;
import org.example.dto.CommentRequest;
import org.example.dto.CommentResponse;
import org.example.service.CommentService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /**
     * 发表评论或回复
     * POST /api/comment/{userId}
     */
    @PostMapping("/{userId}")
    public Result<CommentResponse> addComment(
            @PathVariable("userId") Long userId,
            @Valid @RequestBody CommentRequest request) {
        CommentResponse response = commentService.addComment(userId, request);
        return Result.success(response, "评论发表成功");
    }

    /**
     * 删除评论（仅本人可删）
     * DELETE /api/comment/{userId}/{commentId}
     */
    @DeleteMapping("/{userId}/{commentId}")
    public Result<Void> deleteComment(
            @PathVariable("userId") Long userId,
            @PathVariable("commentId") Long commentId) {
        commentService.deleteComment(userId, commentId);
        return Result.success("评论删除成功");
    }

    /**
     * 获取景点评论列表（分页，含子回复）
     * GET /api/comment/attraction/{attractionId}?page=1&size=10&sortBy=time&userId=1
     */
    @GetMapping("/attraction/{attractionId}")
    public Result<IPage<CommentResponse>> getAttractionComments(
            @PathVariable("attractionId") Long attractionId,
            @RequestParam(name = "page", defaultValue = "1") int page,
            @RequestParam(name = "size", defaultValue = "10") int size,
            @RequestParam(name = "sortBy", defaultValue = "time") String sortBy,
            @RequestParam(name = "userId", required = false) Long userId) {
        IPage<CommentResponse> result = commentService.getAttractionComments(
                attractionId, page, size, sortBy, userId);
        return Result.success(result);
    }
}
