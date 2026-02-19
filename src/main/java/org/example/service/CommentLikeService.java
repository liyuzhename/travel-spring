package org.example.service;

public interface CommentLikeService {

    /**
     * 点赞评论（已点赞则取消，实现切换）
     * @return true=点赞成功, false=已取消点赞
     */
    boolean toggleLike(Long userId, Long commentId);

    /** 查询用户是否已点赞某评论 */
    boolean isLiked(Long userId, Long commentId);
}
