package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.BannerResponse;
import org.example.entity.Attraction;
import org.example.entity.Banner;
import org.example.mapper.AttractionMapper;
import org.example.mapper.BannerMapper;
import org.example.service.BannerService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 轮播图前台服务实现类
 * 后台管理方法已迁移至 AdminServiceImpl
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
