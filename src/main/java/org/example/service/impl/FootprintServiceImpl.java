package org.example.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.FootprintRequest;
import org.example.dto.FootprintResponse;
import org.example.entity.Attraction;
import org.example.entity.Footprint;
import org.example.entity.User;
import org.example.exception.BusinessException;
import org.example.mapper.AttractionMapper;
import org.example.mapper.FootprintMapper;
import org.example.mapper.UserMapper;
import org.example.service.FootprintService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Slf4j
@Service
@RequiredArgsConstructor
public class FootprintServiceImpl implements FootprintService {

    private final FootprintMapper footprintMapper;
    private final UserMapper userMapper;
    private final AttractionMapper attractionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FootprintResponse addFootprint(Long userId, FootprintRequest request) {
        log.info("用户{}添加足迹，景点ID: {}", userId, request.getAttractionId());

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        Attraction attraction = attractionMapper.selectById(request.getAttractionId());
        if (attraction == null) {
            throw new BusinessException("景点不存在");
        }

        Footprint footprint = new Footprint();
        footprint.setUserId(userId);
        footprint.setAttractionId(request.getAttractionId());
        footprint.setVisitDate(request.getVisitDate() != null ? request.getVisitDate() : LocalDate.now());
        footprint.setNotes(request.getNotes());
        footprint.setIsPublic(request.getIsPublic() != null ? request.getIsPublic() : 1);

        footprintMapper.insert(footprint);
        log.info("足迹添加成功，足迹ID: {}", footprint.getId());

        FootprintResponse response = new FootprintResponse();
        response.setId(footprint.getId());
        response.setUserId(footprint.getUserId());
        response.setUserNickname(user.getNickname());
        response.setAttractionId(footprint.getAttractionId());
        response.setVisitDate(footprint.getVisitDate());
        response.setNotes(footprint.getNotes());
        response.setIsPublic(footprint.getIsPublic());
        response.setCreatedTime(footprint.getCreatedTime());
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFootprint(Long userId, Long footprintId) {
        log.info("用户{}删除足迹，足迹ID: {}", userId, footprintId);

        Footprint footprint = footprintMapper.selectById(footprintId);
        if (footprint == null) {
            throw new BusinessException("足迹记录不存在");
        }
        if (!footprint.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权删除该足迹");
        }

        footprintMapper.deleteById(footprintId);
        log.info("足迹删除成功，足迹ID: {}", footprintId);
    }

    @Override
    public IPage<FootprintResponse> getMyFootprints(Long userId, int page, int size) {
        log.info("查询用户{}的足迹列表，page: {}, size: {}", userId, page, size);

        if (userMapper.selectById(userId) == null) {
            throw new BusinessException("用户不存在");
        }

        Page<FootprintResponse> pageParam = new Page<>(page, size);
        return footprintMapper.selectFootprintsByUserId(pageParam, userId);
    }

    @Override
    public IPage<FootprintResponse> getPublicFootprints(Long targetUserId, int page, int size) {
        log.info("查询用户{}的公开足迹，page: {}, size: {}", targetUserId, page, size);

        if (userMapper.selectById(targetUserId) == null) {
            throw new BusinessException("用户不存在");
        }

        Page<FootprintResponse> pageParam = new Page<>(page, size);
        return footprintMapper.selectPublicFootprintsByUserId(pageParam, targetUserId);
    }
}
