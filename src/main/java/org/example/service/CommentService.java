package org.example.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.example.dto.CommentRequest;
import org.example.dto.CommentResponse;

public interface CommentService {

    /** 发表评论或回复 */
    CommentResponse addComment(Long userId, CommentRequest request);

    /** 删除评论（仅本人可删） */
    void deleteComment(Long userId, Long commentId);

    /**
     * 分页获取景点评论列表（含子回复）
     * @param sortBy 排序方式：time（按时间）或 likes（按热度）
     */
    IPage<CommentResponse> getAttractionComments(Long attractionId, int page, int size,
                                                  String sortBy, Long currentUserId);
}
