package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.BannerResponse;
import org.example.dto.BannerSaveRequest;
import org.example.entity.Attraction;
import org.example.entity.Banner;
import org.example.exception.BusinessException;
import org.example.mapper.AttractionMapper;
import org.example.mapper.BannerMapper;
import org.example.service.BannerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 轮播图服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BannerServiceImpl implements BannerService {

    private final BannerMapper bannerMapper;
    private final AttractionMapper attractionMapper;

    @Override
    public List<BannerResponse> getActiveBanners() {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Banner::getStatus, 1)
                .orderByDesc(Banner::getSortOrder)
                .orderByAsc(Banner::getId);
        List<Banner> banners = bannerMapper.selectList(wrapper);
        return banners.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    public List<BannerResponse> getAllBanners() {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Banner::getSortOrder).orderByAsc(Banner::getId);
        List<Banner> banners = bannerMapper.selectList(wrapper);
        return banners.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BannerResponse createBanner(BannerSaveRequest request) {
        log.info("新增轮播图，标题: {}", request.getTitle());

        if (!StringUtils.hasText(request.getTitle())) {
            throw new BusinessException("标题不能为空");
        }
        if (!StringUtils.hasText(request.getImageUrl())) {
            throw new BusinessException("图片URL不能为空");
        }
        if (request.getAttractionId() != null && attractionMapper.selectById(request.getAttractionId()) == null) {
            throw new BusinessException("关联景点不存在");
        }

        Banner banner = new Banner();
        copyRequestToBanner(request, banner);
        bannerMapper.insert(banner);

        log.info("新增轮播图成功，ID: {}", banner.getId());
        return convertToResponse(banner);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BannerResponse updateBanner(Long bannerId, BannerSaveRequest request) {
        log.info("编辑轮播图，ID: {}", bannerId);

        Banner banner = bannerMapper.selectById(bannerId);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        if (request.getAttractionId() != null && attractionMapper.selectById(request.getAttractionId()) == null) {
            throw new BusinessException("关联景点不存在");
        }

        copyRequestToBanner(request, banner);
        bannerMapper.updateById(banner);

        log.info("编辑轮播图成功，ID: {}", bannerId);
        return convertToResponse(banner);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBanner(Long bannerId) {
        log.info("删除轮播图，ID: {}", bannerId);

        Banner banner = bannerMapper.selectById(bannerId);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        bannerMapper.deleteById(bannerId);
        log.info("删除轮播图成功，ID: {}", bannerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBannerStatus(Long bannerId, Integer status) {
        log.info("修改轮播图状态，ID: {}, 状态: {}", bannerId, status);

        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值非法，0-禁用 1-启用");
        }
        Banner banner = bannerMapper.selectById(bannerId);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        banner.setStatus(status);
        bannerMapper.updateById(banner);
        log.info("修改轮播图状态成功，ID: {}, 状态: {}", bannerId, status == 1 ? "启用" : "禁用");
    }

    private void copyRequestToBanner(BannerSaveRequest request, Banner banner) {
        if (StringUtils.hasText(request.getTitle())) banner.setTitle(request.getTitle());
        if (StringUtils.hasText(request.getImageUrl())) banner.setImageUrl(request.getImageUrl());
        banner.setLinkUrl(request.getLinkUrl());
        banner.setAttractionId(request.getAttractionId());
        if (request.getSortOrder() != null) banner.setSortOrder(request.getSortOrder());
        if (request.getStatus() != null) banner.setStatus(request.getStatus());
    }

    private BannerResponse convertToResponse(Banner banner) {
        BannerResponse response = new BannerResponse();
        response.setId(banner.getId());
        response.setTitle(banner.getTitle());
        response.setImageUrl(banner.getImageUrl());
        response.setLinkUrl(banner.getLinkUrl());
        response.setAttractionId(banner.getAttractionId());
        response.setSortOrder(banner.getSortOrder());
        response.setStatus(banner.getStatus());
        response.setCreatedTime(banner.getCreatedTime());
        response.setUpdatedTime(banner.getUpdatedTime());

        if (banner.getAttractionId() != null) {
            Attraction attraction = attractionMapper.selectById(banner.getAttractionId());
            if (attraction != null) {
                response.setAttractionName(attraction.getName());
            }
        }
        return response;
    }
}
