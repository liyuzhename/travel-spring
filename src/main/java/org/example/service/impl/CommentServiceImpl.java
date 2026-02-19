package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.CommentRequest;
import org.example.dto.CommentResponse;
import org.example.entity.Attraction;
import org.example.entity.Comment;
import org.example.entity.CommentLike;
import org.example.entity.User;
import org.example.exception.BusinessException;
import org.example.mapper.AttractionMapper;
import org.example.mapper.CommentLikeMapper;
import org.example.mapper.CommentMapper;
import org.example.mapper.UserMapper;
import org.example.service.CommentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final CommentLikeMapper commentLikeMapper;
    private final UserMapper userMapper;
    private final AttractionMapper attractionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentResponse addComment(Long userId, CommentRequest request) {
        log.info("用户{}发表评论，景点ID: {}, parentId: {}", userId, request.getAttractionId(), request.getParentId());

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Attraction attraction = attractionMapper.selectById(request.getAttractionId());
        if (attraction == null) {
            throw new BusinessException("景点不存在");
        }

        long parentId = (request.getParentId() == null || request.getParentId() <= 0) ? 0L : request.getParentId();
        if (parentId != 0L) {
            Comment parent = commentMapper.selectById(parentId);
            if (parent == null || parent.getDeleted() == 1) {
                throw new BusinessException("被回复的评论不存在");
            }
        }

        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setAttractionId(request.getAttractionId());
        comment.setContent(request.getContent());
        comment.setParentId(parentId);
        comment.setLikes(0);
        commentMapper.insert(comment);

        // 更新景点评论数
        int currentCount = attraction.getCommentCount() == null ? 0 : attraction.getCommentCount();
        attraction.setCommentCount(currentCount + 1);
        attractionMapper.updateById(attraction);

        log.info("评论发表成功，评论ID: {}", comment.getId());
        return buildResponse(comment, user, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long userId, Long commentId) {
        log.info("用户{}删除评论，评论ID: {}", userId, commentId);

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getDeleted() == 1) {
            throw new BusinessException("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权删除该评论");
        }

        commentMapper.deleteById(commentId);

        // 更新景点评论数
        Attraction attraction = attractionMapper.selectById(comment.getAttractionId());
        if (attraction != null && attraction.getCommentCount() != null && attraction.getCommentCount() > 0) {
            attraction.setCommentCount(attraction.getCommentCount() - 1);
            attractionMapper.updateById(attraction);
        }

        log.info("评论删除成功，评论ID: {}", commentId);
    }

    @Override
    public IPage<CommentResponse> getAttractionComments(Long attractionId, int page, int size,
                                                         String sortBy, Long currentUserId) {
        log.info("查询景点评论列表，景点ID: {}, page: {}, size: {}, sortBy: {}", attractionId, page, size, sortBy);

        String sortField = "likes".equalsIgnoreCase(sortBy) ? "c.likes" : "c.created_time";

        Page<CommentResponse> pageParam = new Page<>(page, size);
        IPage<CommentResponse> result = commentMapper.selectTopCommentsByAttractionId(
                pageParam, attractionId, sortField);

        List<Long> topCommentIds = result.getRecords().stream()
                .map(CommentResponse::getId)
                .collect(Collectors.toList());

        Set<Long> likedIds = getLikedCommentIds(currentUserId, topCommentIds);

        for (CommentResponse comment : result.getRecords()) {
            comment.setIsLiked(likedIds.contains(comment.getId()));
            List<CommentResponse> replies = commentMapper.selectRepliesByParentId(comment.getId());
            if (!replies.isEmpty()) {
                Set<Long> replyIds = replies.stream().map(CommentResponse::getId).collect(Collectors.toSet());
                Set<Long> likedReplyIds = getLikedCommentIds(currentUserId, replyIds);
                replies.forEach(r -> r.setIsLiked(likedReplyIds.contains(r.getId())));
            }
            comment.setReplies(replies);
        }

        return result;
    }

    private Set<Long> getLikedCommentIds(Long userId, Collection<Long> commentIds) {
        if (userId == null || commentIds == null || commentIds.isEmpty()) {
            return Collections.emptySet();
        }
        return commentLikeMapper.selectLikedCommentIds(userId, commentIds);
    }

    private CommentResponse buildResponse(Comment comment, User user, Boolean isLiked) {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setUserId(comment.getUserId());
        response.setUserNickname(user.getNickname());
        response.setUserAvatar(user.getAvatar());
        response.setAttractionId(comment.getAttractionId());
        response.setContent(comment.getContent());
        response.setParentId(comment.getParentId());
        response.setLikes(comment.getLikes());
        response.setIsLiked(isLiked);
        response.setCreatedTime(comment.getCreatedTime());
        return response;
    }
}
