package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.*;
import org.example.entity.Attraction;
import org.example.entity.Banner;
import org.example.entity.City;
import org.example.entity.Comment;
import org.example.entity.User;
import org.example.exception.BusinessException;
import org.example.mapper.*;
import org.example.service.AdminService;
import org.example.service.AttractionService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 后台管理服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AttractionMapper attractionMapper;
    private final CityMapper cityMapper;
    private final UserMapper userMapper;
    private final CommentMapper commentMapper;
    private final AdminMapper adminMapper;
    private final BannerMapper bannerMapper;
    private final AttractionService attractionService;
    private final ObjectMapper objectMapper;

    // ==================== 4.1 景点数据管理 ====================

    @Override
    public IPage<AttractionResponse> listAttractions(AdminAttractionQueryRequest request) {
        log.info("后台查询景点列表，关键词: {}, 城市ID: {}", request.getKeyword(), request.getCityId());

        AttractionQueryRequest query = new AttractionQueryRequest();
        query.setPage(request.getPage() == null || request.getPage() < 1 ? 1 : request.getPage());
        query.setSize(request.getSize() == null || request.getSize() < 1 ? 10 : request.getSize());
        query.setKeyword(request.getKeyword());
        query.setCityId(request.getCityId());

        return attractionService.queryAttractions(query, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AttractionResponse createAttraction(AttractionSaveRequest request) {
        log.info("后台新增景点，名称: {}", request.getName());

        if (!StringUtils.hasText(request.getName())) {
            throw new BusinessException("景点名称不能为空");
        }
        if (request.getCityId() == null) {
            throw new BusinessException("所属城市不能为空");
        }
        if (cityMapper.selectById(request.getCityId()) == null) {
            throw new BusinessException("所属城市不存在");
        }

        Attraction attraction = new Attraction();
        copyRequestToAttraction(request, attraction);
        attraction.setViewCount(0);
        attraction.setCollectCount(0);
        attraction.setCommentCount(0);

        attractionMapper.insert(attraction);
        log.info("后台新增景点成功，ID: {}", attraction.getId());
        return attractionService.getAttractionDetail(attraction.getId(), null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AttractionResponse updateAttraction(Long attractionId, AttractionSaveRequest request) {
        log.info("后台编辑景点，ID: {}", attractionId);

        Attraction attraction = attractionMapper.selectById(attractionId);
        if (attraction == null) {
            throw new BusinessException("景点不存在");
        }
        if (request.getCityId() != null && cityMapper.selectById(request.getCityId()) == null) {
            throw new BusinessException("所属城市不存在");
        }

        copyRequestToAttraction(request, attraction);
        attractionMapper.updateById(attraction);
        log.info("后台编辑景点成功，ID: {}", attractionId);
        return attractionService.getAttractionDetail(attractionId, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAttraction(Long attractionId) {
        log.info("后台删除景点，ID: {}", attractionId);

        Attraction attraction = attractionMapper.selectById(attractionId);
        if (attraction == null) {
            throw new BusinessException("景点不存在");
        }
        attractionMapper.deleteById(attractionId);
        log.info("后台删除景点成功，ID: {}", attractionId);
    }

    /**
     * 将请求DTO中的字段复制到景点实体（非空字段覆盖）
     */
    private void copyRequestToAttraction(AttractionSaveRequest request, Attraction attraction) {
        if (request.getCityId() != null) attraction.setCityId(request.getCityId());
        if (StringUtils.hasText(request.getName())) attraction.setName(request.getName());
        if (request.getDescription() != null) attraction.setDescription(request.getDescription());
        if (request.getRating() != null) attraction.setRating(request.getRating());
        if (request.getAddress() != null) attraction.setAddress(request.getAddress());
        if (request.getOpeningHours() != null) attraction.setOpeningHours(request.getOpeningHours());
        if (request.getTicketPrice() != null) attraction.setTicketPrice(request.getTicketPrice());

        // images 和 tags 序列化为 JSON 字符串存储
        try {
            if (request.getImages() != null) {
                attraction.setImages(objectMapper.writeValueAsString(request.getImages()));
            }
            if (request.getTags() != null) {
                attraction.setTags(objectMapper.writeValueAsString(request.getTags()));
            }
        } catch (Exception e) {
            log.error("序列化景点 images/tags 失败", e);
            throw new BusinessException("图片或标签格式不正确");
        }
    }

    // ==================== 4.2 城市数据管理 ====================

    @Override
    public IPage<CityResponse> listCities(AdminCityQueryRequest request) {
        log.info("后台查询城市列表，关键词: {}", request.getKeyword());

        if (request.getPage() == null || request.getPage() < 1) request.setPage(1);
        if (request.getSize() == null || request.getSize() < 1 || request.getSize() > 100) request.setSize(10);

        Page<City> page = new Page<>(request.getPage(), request.getSize());
        LambdaQueryWrapper<City> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(request.getKeyword())) {
            String kw = request.getKeyword().trim();
            wrapper.like(City::getCityName, kw).or().like(City::getProvince, kw);
        }
        wrapper.orderByDesc(City::getHotScore).orderByAsc(City::getId);

        IPage<City> cityPage = cityMapper.selectPage(page, wrapper);

        return cityPage.convert(this::convertCityToResponse);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CityResponse createCity(CitySaveRequest request) {
        log.info("后台新增城市，名称: {}", request.getCityName());

        if (!StringUtils.hasText(request.getCityName())) {
            throw new BusinessException("城市名称不能为空");
        }

        LambdaQueryWrapper<City> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(City::getCityName, request.getCityName());
        if (cityMapper.selectOne(wrapper) != null) {
            throw new BusinessException("城市名称已存在");
        }

        City city = new City();
        copyCityRequest(request, city);
        cityMapper.insert(city);
        log.info("后台新增城市成功，ID: {}", city.getId());
        return convertCityToResponse(city);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CityResponse updateCity(Long cityId, CitySaveRequest request) {
        log.info("后台编辑城市，ID: {}", cityId);

        City city = cityMapper.selectById(cityId);
        if (city == null) {
            throw new BusinessException("城市不存在");
        }

        // 名称唯一性校验（排除自身）
        if (StringUtils.hasText(request.getCityName()) &&
                !request.getCityName().equals(city.getCityName())) {
            LambdaQueryWrapper<City> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(City::getCityName, request.getCityName());
            if (cityMapper.selectOne(wrapper) != null) {
                throw new BusinessException("城市名称已存在");
            }
        }

        copyCityRequest(request, city);
        cityMapper.updateById(city);
        log.info("后台编辑城市成功，ID: {}", cityId);
        return convertCityToResponse(city);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCity(Long cityId) {
        log.info("后台删除城市，ID: {}", cityId);

        City city = cityMapper.selectById(cityId);
        if (city == null) {
            throw new BusinessException("城市不存在");
        }

        long attractionCount = attractionMapper.selectCount(
                new LambdaQueryWrapper<Attraction>().eq(Attraction::getCityId, cityId));
        if (attractionCount > 0) {
            throw new BusinessException("该城市下还有 " + attractionCount + " 个景点，请先删除或迁移景点后再删除城市");
        }

        cityMapper.deleteById(cityId);
        log.info("后台删除城市成功，ID: {}", cityId);
    }

    private void copyCityRequest(CitySaveRequest request, City city) {
        if (StringUtils.hasText(request.getCityName())) city.setCityName(request.getCityName());
        if (request.getProvince() != null) city.setProvince(request.getProvince());
        if (request.getDescription() != null) city.setDescription(request.getDescription());
        if (request.getCoverImage() != null) city.setCoverImage(request.getCoverImage());
        if (request.getHotScore() != null) city.setHotScore(request.getHotScore());
    }

    private CityResponse convertCityToResponse(City city) {
        CityResponse response = new CityResponse();
        BeanUtils.copyProperties(city, response);
        long count = attractionMapper.selectCount(
                new LambdaQueryWrapper<Attraction>().eq(Attraction::getCityId, city.getId()));
        response.setAttractionCount((int) count);
        return response;
    }

    // ==================== 4.3 用户管理 ====================

    @Override
    public IPage<AdminUserResponse> listUsers(AdminUserQueryRequest request) {
        log.info("后台查询用户列表，关键词: {}, 状态: {}", request.getKeyword(), request.getStatus());

        if (request.getPage() == null || request.getPage() < 1) request.setPage(1);
        if (request.getSize() == null || request.getSize() < 1 || request.getSize() > 100) request.setSize(10);

        Page<AdminUserResponse> page = new Page<>(request.getPage(), request.getSize());
        String keyword = StringUtils.hasText(request.getKeyword()) ? request.getKeyword().trim() : null;

        IPage<AdminUserResponse> result = adminMapper.selectAdminUserPage(page, keyword, request.getStatus());
        log.info("后台查询用户列表成功，总数: {}", result.getTotal());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Long userId, Integer status) {
        log.info("后台修改用户状态，用户ID: {}, 目标状态: {}", userId, status);

        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值非法，0-禁用 1-启用");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setStatus(status);
        userMapper.updateById(user);
        log.info("后台修改用户状态成功，用户ID: {}, 状态: {}", userId, status == 1 ? "启用" : "禁用");
    }

    @Override
    public AdminUserResponse getUserStats(Long userId) {
        log.info("后台查询用户行为统计，用户ID: {}", userId);

        AdminUserResponse response = adminMapper.selectUserWithStats(userId);
        if (response == null) {
            throw new BusinessException("用户不存在");
        }
        return response;
    }

    // ==================== 4.4 评论审核 ====================

    @Override
    public IPage<AdminCommentResponse> listComments(AdminCommentQueryRequest request) {
        log.info("后台查询评论列表，景点ID: {}, 用户ID: {}, 关键词: {}",
                request.getAttractionId(), request.getUserId(), request.getKeyword());

        if (request.getPage() == null || request.getPage() < 1) request.setPage(1);
        if (request.getSize() == null || request.getSize() < 1 || request.getSize() > 100) request.setSize(10);

        Page<AdminCommentResponse> page = new Page<>(request.getPage(), request.getSize());
        String keyword = StringUtils.hasText(request.getKeyword()) ? request.getKeyword().trim() : null;

        IPage<AdminCommentResponse> result = adminMapper.selectAdminCommentPage(
                page, request.getAttractionId(), request.getUserId(), keyword);
        log.info("后台查询评论列表成功，总数: {}", result.getTotal());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long commentId) {
        log.info("后台删除评论，评论ID: {}", commentId);

        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }

        commentMapper.deleteById(commentId);

        // 同步更新景点评论计数
        if (comment.getParentId() == null || comment.getParentId() == 0) {
            Attraction attraction = attractionMapper.selectById(comment.getAttractionId());
            if (attraction != null && attraction.getCommentCount() != null && attraction.getCommentCount() > 0) {
                attraction.setCommentCount(attraction.getCommentCount() - 1);
                attractionMapper.updateById(attraction);
            }
        }

        log.info("后台删除评论成功，评论ID: {}", commentId);
    }

    // ==================== 4.5 数据统计 ====================

    @Override
    public AdminStatisticsResponse getStatistics() {
        log.info("后台获取数据统计");

        AdminStatisticsResponse response = new AdminStatisticsResponse();

        // 基础计数
        response.setTotalUsers(adminMapper.countTotalUsers());
        response.setTotalAttractions(adminMapper.countTotalAttractions());
        response.setTotalComments(adminMapper.countTotalComments());
        response.setTotalFavorites(adminMapper.countTotalFavorites());

        // 热门景点排行（前10）
        response.setHotAttractions(attractionService.getHotAttractions(null, 10));

        // 热门城市排行（前10）
        response.setHotCities(buildHotCitiesResponse(10));

        // 近7天趋势
        response.setTrend(buildTrendData(7));

        log.info("后台数据统计完成，用户总数: {}, 景点总数: {}, 评论总数: {}, 收藏总数: {}",
                response.getTotalUsers(), response.getTotalAttractions(),
                response.getTotalComments(), response.getTotalFavorites());
        return response;
    }

    /**
     * 构建热门城市列表响应（复用 CityMapper 的 JOIN 查询，避免 N+1）
     */
    private List<CityResponse> buildHotCitiesResponse(int limit) {
        return cityMapper.selectHotCities(limit);
    }

    /**
     * 构建近N天趋势数据
     */
    private List<AdminStatisticsResponse.TrendItem> buildTrendData(int days) {
        List<AdminStatisticsResponse.TrendItem> trend = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate today = LocalDate.now();

        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(formatter);

            AdminStatisticsResponse.TrendItem item = new AdminStatisticsResponse.TrendItem();
            item.setDate(dateStr);
            item.setNewUsers(adminMapper.countNewUsersByDate(dateStr));
            item.setNewComments(adminMapper.countNewCommentsByDate(dateStr));
            item.setNewFavorites(adminMapper.countNewFavoritesByDate(dateStr));
            trend.add(item);
        }
        return trend;
    }

    // ==================== 4.6 轮播图管理 ====================

    @Override
    public List<BannerResponse> getAllBanners() {
        log.info("后台获取全部轮播图列表");
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Banner::getSortOrder).orderByAsc(Banner::getId);
        List<Banner> banners = bannerMapper.selectList(wrapper);
        return banners.stream().map(this::convertBannerToResponse).collect(java.util.stream.Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BannerResponse createBanner(BannerSaveRequest request) {
        log.info("后台新增轮播图，标题: {}", request.getTitle());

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
        copyBannerRequest(request, banner);
        bannerMapper.insert(banner);

        log.info("后台新增轮播图成功，ID: {}", banner.getId());
        return convertBannerToResponse(banner);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BannerResponse updateBanner(Long bannerId, BannerSaveRequest request) {
        log.info("后台编辑轮播图，ID: {}", bannerId);

        Banner banner = bannerMapper.selectById(bannerId);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        if (request.getAttractionId() != null && attractionMapper.selectById(request.getAttractionId()) == null) {
            throw new BusinessException("关联景点不存在");
        }

        copyBannerRequest(request, banner);
        bannerMapper.updateById(banner);

        log.info("后台编辑轮播图成功，ID: {}", bannerId);
        return convertBannerToResponse(banner);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBanner(Long bannerId) {
        log.info("后台删除轮播图，ID: {}", bannerId);

        Banner banner = bannerMapper.selectById(bannerId);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        bannerMapper.deleteById(bannerId);
        log.info("后台删除轮播图成功，ID: {}", bannerId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBannerStatus(Long bannerId, Integer status) {
        log.info("后台修改轮播图状态，ID: {}, 状态: {}", bannerId, status);

        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态值非法，0-禁用 1-启用");
        }
        Banner banner = bannerMapper.selectById(bannerId);
        if (banner == null) {
            throw new BusinessException("轮播图不存在");
        }
        banner.setStatus(status);
        bannerMapper.updateById(banner);
        log.info("后台修改轮播图状态成功，ID: {}, 状态: {}", bannerId, status == 1 ? "启用" : "禁用");
    }

    private void copyBannerRequest(BannerSaveRequest request, Banner banner) {
        if (StringUtils.hasText(request.getTitle())) banner.setTitle(request.getTitle());
        if (StringUtils.hasText(request.getImageUrl())) banner.setImageUrl(request.getImageUrl());
        banner.setLinkUrl(request.getLinkUrl());
        banner.setAttractionId(request.getAttractionId());
        if (request.getSortOrder() != null) banner.setSortOrder(request.getSortOrder());
        if (request.getStatus() != null) banner.setStatus(request.getStatus());
    }

    private BannerResponse convertBannerToResponse(Banner banner) {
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
