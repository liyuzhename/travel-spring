package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.entity.Comment;
import org.example.entity.CommentLike;
import org.example.exception.BusinessException;
import org.example.mapper.CommentLikeMapper;
import org.example.mapper.CommentMapper;
import org.example.service.CommentLikeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentLikeServiceImpl implements CommentLikeService {

    private final CommentLikeMapper commentLikeMapper;
    private final CommentMapper commentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleLike(Long userId, Long commentId) {
        log.info("用户{}对评论{}进行点赞切换", userId, commentId);

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getDeleted() == 1) {
            throw new BusinessException("评论不存在");
        }

        LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentLike::getUserId, userId)
                .eq(CommentLike::getCommentId, commentId);
        CommentLike existing = commentLikeMapper.selectOne(wrapper);

        if (existing != null) {
            // 已点赞，取消点赞
            commentLikeMapper.delete(wrapper);
            comment.setLikes(Math.max(0, comment.getLikes() - 1));
            commentMapper.updateById(comment);
            log.info("取消点赞成功，用户: {}, 评论: {}", userId, commentId);
            return false;
        } else {
            // 未点赞，执行点赞
            CommentLike like = new CommentLike();
            like.setUserId(userId);
            like.setCommentId(commentId);
            commentLikeMapper.insert(like);
            comment.setLikes(comment.getLikes() + 1);
            commentMapper.updateById(comment);
            log.info("点赞成功，用户: {}, 评论: {}", userId, commentId);
            return true;
        }
    }

    @Override
    public boolean isLiked(Long userId, Long commentId) {
        LambdaQueryWrapper<CommentLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentLike::getUserId, userId)
                .eq(CommentLike::getCommentId, commentId);
        return commentLikeMapper.selectCount(wrapper) > 0;
    }
}
