package org.example.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.AttractionQueryRequest;
import org.example.dto.AttractionResponse;
import org.example.entity.Attraction;
import org.example.entity.UserPreference;
import org.example.exception.BusinessException;
import org.example.mapper.AttractionMapper;
import org.example.mapper.CityMapper;
import org.example.mapper.FavoriteMapper;
import org.example.mapper.FootprintMapper;
import org.example.mapper.UserPreferenceMapper;
import org.example.service.AttractionService;
import org.example.service.FavoriteService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.LinkedHashSet;
import java.util.stream.Collectors;

/**
 * 景点服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AttractionServiceImpl implements AttractionService {
    
    private final AttractionMapper attractionMapper;
    private final CityMapper cityMapper;
    private final FavoriteService favoriteService;
    private final FavoriteMapper favoriteMapper;
    private final FootprintMapper footprintMapper;
    private final UserPreferenceMapper userPreferenceMapper;
    private final ObjectMapper objectMapper;

    // 热度评分权重
    private static final double HOT_W_COLLECT = 0.4;
    private static final double HOT_W_COMMENT = 0.3;
    private static final double HOT_W_RATING  = 0.2;
    private static final double HOT_W_VIEW    = 0.1;
    // 收藏行为权重（显式偏好）
    private static final double BEHAVIOR_FAVORITE_WEIGHT  = 1.0;
    // 足迹行为权重（隐式偏好）
    private static final double BEHAVIOR_FOOTPRINT_WEIGHT = 0.6;
    
    @Override
    public IPage<AttractionResponse> queryAttractions(AttractionQueryRequest request, Long userId) {
        log.info("查询景点列表，请求: {}, 用户ID: {}", request, userId);

        // 参数校验
        if (request.getPage() == null || request.getPage() < 1) {
            request.setPage(1);
        }
        if (request.getSize() == null || request.getSize() < 1 || request.getSize() > 100) {
            request.setSize(10);
        }
        
        // 1. 构建查询条件
        LambdaQueryWrapper<Attraction> wrapper = new LambdaQueryWrapper<>();
        
        // 城市筛选
        if (request.getCityId() != null) {
            wrapper.eq(Attraction::getCityId, request.getCityId());
        }
        
        // 关键词搜索（名称或描述）
        if (request.getKeyword() != null && !request.getKeyword().trim().isEmpty()) {
            String keyword = request.getKeyword().trim();
            wrapper.and(w -> w.like(Attraction::getName, keyword)
                    .or().like(Attraction::getDescription, keyword));
        }
        
        // 标签筛选（多个标签之间是OR关系）
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            wrapper.and(w -> {
                for (int i = 0; i < request.getTags().size(); i++) {
                    if (i == 0) {
                        w.like(Attraction::getTags, request.getTags().get(i));
                    } else {
                        w.or().like(Attraction::getTags, request.getTags().get(i));
                    }
                }
            });
        }
        
        // 排序
        String sortBy = request.getSortBy();
        String sortOrder = request.getSortOrder();
        if (sortBy != null && !sortBy.isEmpty()) {
            boolean isAsc = "asc".equalsIgnoreCase(sortOrder);
            switch (sortBy) {
                case "rating":
                    wrapper.orderBy(true, isAsc, Attraction::getRating);
                    break;
                case "collectCount":
                    wrapper.orderBy(true, isAsc, Attraction::getCollectCount);
                    break;
                case "viewCount":
                    wrapper.orderBy(true, isAsc, Attraction::getViewCount);
                    break;
                default:
                    wrapper.orderByDesc(Attraction::getId);
            }
        } else {
            wrapper.orderByDesc(Attraction::getId);
        }
        
        // 2. 分页查询
        Page<Attraction> page = new Page<>(request.getPage(), request.getSize());
        IPage<Attraction> attractionPage = attractionMapper.selectPage(page, wrapper);

        // 3. 全词无结果时，尝试智能拆分搜索（城市名 + 景点名组合，如"北京颐和园"）
        String keyword = request.getKeyword();
        if (attractionPage.getTotal() == 0
                && request.getCityId() == null
                && keyword != null && keyword.trim().length() >= 2) {
            IPage<Attraction> smartPage = smartSplitSearch(keyword.trim(), request.getPage(), request.getSize());
            if (smartPage.getTotal() > 0) {
                attractionPage = smartPage;
                log.info("智能拆分搜索命中，关键词: {}, 结果数: {}", keyword.trim(), smartPage.getTotal());
            }
        }

        // 4. 批量查询城市名称（解决N+1问题）
        List<Attraction> attractions = attractionPage.getRecords();
        Map<Long, String> cityNameMap = buildCityNameMap(attractions);

        // 5. 批量查询收藏状态（解决N+1问题）
        Set<Long> favoritedIds = batchQueryFavoritedIds(userId, attractions);

        // 6. 转换为响应DTO
        Page<AttractionResponse> responsePage = new Page<>(attractionPage.getCurrent(), attractionPage.getSize(), attractionPage.getTotal());
        List<AttractionResponse> responses = attractions.stream()
                .map(attraction -> convertToResponse(attraction, favoritedIds, cityNameMap))
                .collect(Collectors.toList());
        responsePage.setRecords(responses);
        
        log.info("查询景点列表成功，总数: {}, 当前页: {}", responsePage.getTotal(), responsePage.getCurrent());
        return responsePage;
    }
    
    @Override
    public AttractionResponse getAttractionDetail(Long attractionId, Long userId) {
        log.info("获取景点详情，景点ID: {}, 用户ID: {}", attractionId, userId);
        
        Attraction attraction = attractionMapper.selectById(attractionId);
        if (attraction == null) {
            log.warn("景点不存在，景点ID: {}", attractionId);
            throw new BusinessException("景点不存在");
        }
        
        Map<Long, String> cityNameMap = attraction.getCityId() != null ?
                cityMapper.selectBatchIds(List.of(attraction.getCityId())).stream()
                        .collect(Collectors.toMap(org.example.entity.City::getId, org.example.entity.City::getCityName)) :
                Map.of();

        Set<Long> favoritedIds = userId != null
                ? favoriteService.batchGetFavoritedIds(userId, List.of(attractionId))
                : Collections.emptySet();

        AttractionResponse response = convertToResponse(attraction, favoritedIds, cityNameMap);
        log.info("获取景点详情成功，景点: {}", attraction.getName());
        
        return response;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void increaseViewCount(Long attractionId) {
        log.info("增加景点浏览次数，景点ID: {}", attractionId);
        
        Attraction attraction = attractionMapper.selectById(attractionId);
        if (attraction != null) {
            int currentCount = attraction.getViewCount() != null ? attraction.getViewCount() : 0;
            attraction.setViewCount(currentCount + 1);
            attractionMapper.updateById(attraction);
            log.info("增加景点浏览次数成功，景点ID: {}", attractionId);
        }
    }
    
    /**
     * 将Attraction实体转换为AttractionResponse
     */
    private AttractionResponse convertToResponse(Attraction attraction, Set<Long> favoritedIds, Map<Long, String> cityNameMap) {
        AttractionResponse response = new AttractionResponse();
        BeanUtils.copyProperties(attraction, response);
        
        // 解析JSON字段为List
        try {
            if (attraction.getImages() != null && !attraction.getImages().isEmpty()) {
                response.setImages(objectMapper.readValue(attraction.getImages(), new TypeReference<List<String>>() {}));
            } else {
                response.setImages(new ArrayList<>());
            }
            
            if (attraction.getTags() != null && !attraction.getTags().isEmpty()) {
                response.setTags(objectMapper.readValue(attraction.getTags(), new TypeReference<List<String>>() {}));
            } else {
                response.setTags(new ArrayList<>());
            }
        } catch (Exception e) {
            log.error("解析JSON字段失败，景点ID: {}", attraction.getId(), e);
            response.setImages(new ArrayList<>());
            response.setTags(new ArrayList<>());
        }
        
        // 从预查询的Map中获取城市名称
        if (attraction.getCityId() != null) {
            response.setCityName(cityNameMap.get(attraction.getCityId()));
        }
        
        // 计数字段默认为0，防止前端 formatCount 出现 undefined
        if (response.getViewCount() == null) response.setViewCount(0);
        if (response.getCollectCount() == null) response.setCollectCount(0);
        if (response.getCommentCount() == null) response.setCommentCount(0);

        // 从批量查询结果中判断是否已收藏
        response.setIsFavorited(favoritedIds.contains(attraction.getId()));
        
        return response;
    }
    
    @Override
    public List<AttractionResponse> recommendAttractions(Long userId, Long cityId, int limit) {
        log.info("混合推荐景点，用户ID: {}, 城市ID: {}, 数量: {}", userId, cityId, limit);

        if (limit <= 0 || limit > 100) {
            limit = 10;
        }

        // ── 阶段一：拉取用户多维度行为数据 ────────────────────────────────────
        List<String> userTags = new ArrayList<>();
        Set<Long> favoritedIds = new HashSet<>();
        Set<Long> footprintIds = new HashSet<>();

        if (userId != null) {
            // 偏好标签（修正：preference_type = "attraction_tag"）
            List<UserPreference> prefs = userPreferenceMapper.selectList(
                    new LambdaQueryWrapper<UserPreference>()
                            .eq(UserPreference::getUserId, userId)
                            .eq(UserPreference::getPreferenceType, "attraction_tag"));
            userTags = prefs.stream().map(UserPreference::getPreferenceValue).collect(Collectors.toList());

            // 收藏历史（显式偏好）
            List<Long> favList = favoriteMapper.selectAllAttractionIdsByUserId(userId);
            favoritedIds.addAll(favList);

            // 足迹历史（隐式偏好）
            List<Long> fpList = footprintMapper.selectAllAttractionIdsByUserId(userId);
            footprintIds.addAll(fpList);

            log.info("用户偏好标签: {}, 收藏景点数: {}, 足迹景点数: {}",
                    userTags, favoritedIds.size(), footprintIds.size());
        }

        // 合并行为历史（收藏 ∪ 足迹）
        Set<Long> historyIds = new HashSet<>();
        historyIds.addAll(favoritedIds);
        historyIds.addAll(footprintIds);

        // ── 阶段二：冷启动策略——动态确定三路权重 ──────────────────────────────
        boolean hasPrefs    = !userTags.isEmpty();
        boolean hasBehavior = !historyIds.isEmpty();

        double alpha, beta, gamma;
        if (userId == null || (!hasPrefs && !hasBehavior)) {
            // 未登录 / 无任何数据 → 纯热度推荐
            alpha = 0.0; beta = 0.0; gamma = 1.0;
        } else if (hasPrefs && hasBehavior) {
            // 有偏好且有行为 → 三路混合
            alpha = 0.4; beta = 0.4; gamma = 0.2;
        } else if (hasPrefs) {
            // 仅有偏好，无行为 → 内容过滤 + 热度
            alpha = 0.7; beta = 0.0; gamma = 0.3;
        } else {
            // 仅有行为，无偏好设置 → 协同过滤 + 热度
            alpha = 0.0; beta = 0.6; gamma = 0.4;
        }
        log.info("推荐权重 α(CBF)={}, β(IBCF)={}, γ(Hot)={}", alpha, beta, gamma);

        // ── 阶段三：获取候选景点（过滤掉已访问过的景点）──────────────────────
        LambdaQueryWrapper<Attraction> candidateWrapper = new LambdaQueryWrapper<>();
        if (cityId != null) {
            candidateWrapper.eq(Attraction::getCityId, cityId);
        }
        if (!historyIds.isEmpty()) {
            candidateWrapper.notIn(Attraction::getId, historyIds);
        }
        // 预取足够多的候选，用于后续内存打分排序（最多取 limit*10 条）
        candidateWrapper.last("LIMIT " + Math.min(limit * 10, 500));
        List<Attraction> candidates = attractionMapper.selectList(candidateWrapper);

        if (candidates.isEmpty()) {
            log.info("候选景点为空，回退至全量热门推荐");
            return getHotAttractions(cityId, limit);
        }

        // ── 阶段四：计算 IBCF 协同过滤得分 ──────────────────────────────────
        Map<Long, Double> ibcfScoreMap = new HashMap<>();
        if (beta > 0 && !historyIds.isEmpty()) {
            ibcfScoreMap = computeIBCFScores(userId, historyIds,
                    candidates.stream().map(Attraction::getId).collect(Collectors.toList()),
                    favoritedIds, footprintIds);
        }

        // ── 阶段五：归一化热度得分的最大值（用于 Min-Max 归一化）──────────────
        final List<String> finalUserTags = userTags;
        double maxHot = candidates.stream()
                .mapToDouble(this::computeHotScore)
                .max().orElse(1.0);
        if (maxHot == 0) maxHot = 1.0;

        // ── 阶段六：对每个候选景点计算综合得分，排序取 Top-N ─────────────────
        final double finalAlpha = alpha, finalBeta = beta, finalGamma = gamma;
        final double finalMaxHot = maxHot;
        final Map<Long, Double> finalIbcfScoreMap = ibcfScoreMap;

        List<Attraction> ranked = candidates.stream()
                .sorted(Comparator.comparingDouble((Attraction a) -> {
                    List<String> aTags = parseTagsSafely(a.getTags(), a.getId());

                    // CBF：Jaccard 相似度（用户偏好标签 ∩ 景点标签）
                    double cbf = computeJaccardScore(finalUserTags, aTags);

                    // IBCF：基于物品协同过滤预测分（已归一化）
                    double ibcf = finalIbcfScoreMap.getOrDefault(a.getId(), 0.0);

                    // 热度：Min-Max 归一化
                    double hot = computeHotScore(a) / finalMaxHot;

                    return -(finalAlpha * cbf + finalBeta * ibcf + finalGamma * hot);
                }))
                .limit(limit)
                .collect(Collectors.toList());

        List<AttractionResponse> responses = convertToResponseList(ranked, userId);
        log.info("混合推荐景点完成，返回数量: {}", responses.size());
        return responses;
    }

    /**
     * 基于物品的协同过滤（IBCF）得分计算。
     *
     * <p>算法步骤：
     * <ol>
     *   <li>从用户行为历史（收藏+足迹）出发，在全站找到与用户有相同行为的邻居用户集合。</li>
     *   <li>统计邻居用户对各候选景点的交互次数，作为共现强度。</li>
     *   <li>分别对收藏（权重1.0）和足迹（权重0.6）叠加，并除以邻居总数归一化。</li>
     * </ol>
     *
     * @param userId       目标用户ID
     * @param historyIds   用户历史行为景点ID集合（收藏∪足迹）
     * @param candidateIds 候选景点ID列表
     * @param favoritedIds 用户收藏景点ID集合
     * @param footprintIds 用户足迹景点ID集合
     * @return 各候选景点的IBCF预测分（值域[0,1]）
     */
    private Map<Long, Double> computeIBCFScores(Long userId, Set<Long> historyIds,
                                                 List<Long> candidateIds,
                                                 Set<Long> favoritedIds,
                                                 Set<Long> footprintIds) {
        Map<Long, Double> scores = new HashMap<>();
        if (historyIds.isEmpty() || candidateIds.isEmpty()) return scores;

        // 1. 找收藏维度的邻居用户
        Set<Long> favNeighbors = new HashSet<>(
                favoriteMapper.selectNeighborUserIdsByAttractionIds(historyIds, userId));
        // 2. 找足迹维度的邻居用户
        Set<Long> fpNeighbors = new HashSet<>(
                footprintMapper.selectNeighborUserIdsByAttractionIds(historyIds, userId));

        Set<Long> allNeighbors = new HashSet<>();
        allNeighbors.addAll(favNeighbors);
        allNeighbors.addAll(fpNeighbors);

        if (allNeighbors.isEmpty()) {
            log.debug("IBCF：未找到邻居用户，跳过协同过滤");
            return scores;
        }
        log.debug("IBCF：邻居用户数={}", allNeighbors.size());

        double neighborCount = allNeighbors.size();

        // 3. 统计邻居对候选景点的收藏数
        List<Map<String, Object>> favCounts =
                favoriteMapper.countFavoritesByUsersAndAttractions(allNeighbors, candidateIds);
        for (Map<String, Object> row : favCounts) {
            Long aid = toLong(row.get("attraction_id"));
            double cnt = toDouble(row.get("cnt"));
            scores.merge(aid, BEHAVIOR_FAVORITE_WEIGHT * cnt / neighborCount, Double::sum);
        }

        // 4. 统计邻居对候选景点的足迹数
        List<Map<String, Object>> fpCounts =
                footprintMapper.countFootprintsByUsersAndAttractions(allNeighbors, candidateIds);
        for (Map<String, Object> row : fpCounts) {
            Long aid = toLong(row.get("attraction_id"));
            double cnt = toDouble(row.get("cnt"));
            scores.merge(aid, BEHAVIOR_FOOTPRINT_WEIGHT * cnt / neighborCount, Double::sum);
        }

        // 5. 将原始分归一化到 [0, 1]
        double maxScore = scores.values().stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        if (maxScore > 0) {
            scores.replaceAll((k, v) -> v / maxScore);
        }

        return scores;
    }

    /**
     * 计算用户偏好标签与景点标签之间的 Jaccard 相似度。
     *
     * <p>公式：|UserTags ∩ AttractionTags| / |UserTags ∪ AttractionTags|
     *
     * @param userTags       用户偏好标签列表
     * @param attractionTags 景点标签列表
     * @return Jaccard 相似度，值域 [0, 1]
     */
    private double computeJaccardScore(List<String> userTags, List<String> attractionTags) {
        if (userTags.isEmpty() || attractionTags.isEmpty()) return 0.0;
        Set<String> uSet = new HashSet<>(userTags);
        Set<String> aSet = new HashSet<>(attractionTags);
        Set<String> intersection = new HashSet<>(uSet);
        intersection.retainAll(aSet);
        Set<String> union = new HashSet<>(uSet);
        union.addAll(aSet);
        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }

    /**
     * 计算景点热度原始分。
     *
     * <p>公式：0.4×collectCount + 0.3×commentCount + 0.2×rating×20 + 0.1×viewCount
     *
     * @param a 景点实体
     * @return 热度原始分（未归一化）
     */
    private double computeHotScore(Attraction a) {
        double collect = a.getCollectCount() != null ? a.getCollectCount() : 0;
        double comment = a.getCommentCount() != null ? a.getCommentCount() : 0;
        double rating  = a.getRating() != null ? a.getRating().doubleValue() : 0.0;
        double view    = a.getViewCount() != null ? a.getViewCount() : 0;
        return HOT_W_COLLECT * collect
                + HOT_W_COMMENT * comment
                + HOT_W_RATING  * rating * 20
                + HOT_W_VIEW    * view;
    }

    private static Long toLong(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Long) return (Long) obj;
        return ((Number) obj).longValue();
    }

    private static double toDouble(Object obj) {
        if (obj == null) return 0.0;
        return ((Number) obj).doubleValue();
    }
    
    @Override
    public List<AttractionResponse> getHotAttractions(Long cityId, int limit) {
        log.info("获取热门景点排行榜，城市ID: {}, 数量: {}", cityId, limit);
        
        if (limit <= 0 || limit > 100) {
            limit = 10;
        }
        
        LambdaQueryWrapper<Attraction> wrapper = new LambdaQueryWrapper<>();
        
        if (cityId != null) {
            wrapper.eq(Attraction::getCityId, cityId);
        }
        
        wrapper.orderByDesc(Attraction::getCollectCount)
                .orderByDesc(Attraction::getCommentCount)
                .orderByDesc(Attraction::getRating)
                .orderByDesc(Attraction::getViewCount)
                .last("LIMIT " + limit);
        
        List<Attraction> attractions = attractionMapper.selectList(wrapper);
        Map<Long, String> cityNameMap = buildCityNameMap(attractions);
        
        List<AttractionResponse> responses = attractions.stream()
                .map(attraction -> convertToResponse(attraction, Collections.emptySet(), cityNameMap))
                .collect(Collectors.toList());
        
        log.info("获取热门景点排行榜成功，返回数量: {}", responses.size());
        return responses;
    }
    
    @Override
    public List<AttractionResponse> getSimilarAttractions(Long attractionId, int limit, Long userId) {
        log.info("获取相似景点推荐，景点ID: {}, 数量: {}, 用户ID: {}", attractionId, limit, userId);
        
        if (limit <= 0 || limit > 50) {
            limit = 10;
        }
        
        // 1. 获取原景点信息
        Attraction sourceAttraction = attractionMapper.selectById(attractionId);
        if (sourceAttraction == null) {
            log.warn("景点不存在，景点ID: {}", attractionId);
            throw new BusinessException("景点不存在");
        }
        
        // 2. 解析原景点的标签
        final List<String> sourceTags = parseTagsSafely(sourceAttraction.getTags(), attractionId);
        
        if (sourceTags.isEmpty()) {
            log.info("原景点无标签，返回同城市的热门景点");
            LambdaQueryWrapper<Attraction> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Attraction::getCityId, sourceAttraction.getCityId())
                    .ne(Attraction::getId, attractionId)
                    .orderByDesc(Attraction::getCollectCount)
                    .orderByDesc(Attraction::getRating)
                    .last("LIMIT " + limit);
            
            return convertToResponseList(attractionMapper.selectList(wrapper), userId);
        }
        
        // 3. 查找具有相似标签的景点（优先同城市）
        LambdaQueryWrapper<Attraction> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(Attraction::getId, attractionId)
                .eq(Attraction::getCityId, sourceAttraction.getCityId())
                .and(w -> {
                    for (int i = 0; i < sourceTags.size(); i++) {
                        if (i == 0) {
                            w.like(Attraction::getTags, sourceTags.get(i));
                        } else {
                            w.or().like(Attraction::getTags, sourceTags.get(i));
                        }
                    }
                })
                .orderByDesc(Attraction::getRating)
                .orderByDesc(Attraction::getCollectCount)
                .last("LIMIT " + limit);
        
        List<Attraction> attractions = attractionMapper.selectList(wrapper);
        
        // 如果同城市的相似景点不够，补充其他城市的相似景点
        if (attractions.size() < limit) {
            int remainingCount = limit - attractions.size();
            Set<Long> existingIds = attractions.stream().map(Attraction::getId).collect(Collectors.toSet());
            existingIds.add(attractionId);
            
            LambdaQueryWrapper<Attraction> otherCityWrapper = new LambdaQueryWrapper<>();
            otherCityWrapper.notIn(Attraction::getId, existingIds)
                    .and(w -> {
                        for (int i = 0; i < sourceTags.size(); i++) {
                            if (i == 0) {
                                w.like(Attraction::getTags, sourceTags.get(i));
                            } else {
                                w.or().like(Attraction::getTags, sourceTags.get(i));
                            }
                        }
                    })
                    .orderByDesc(Attraction::getRating)
                    .orderByDesc(Attraction::getCollectCount)
                    .last("LIMIT " + remainingCount);
            
            attractions.addAll(attractionMapper.selectList(otherCityWrapper));
        }
        
        List<AttractionResponse> responses = convertToResponseList(attractions, userId);
        log.info("获取相似景点推荐成功，返回数量: {}", responses.size());
        return responses;
    }
    
    /**
     * 安全解析景点标签JSON
     */
    private List<String> parseTagsSafely(String tagsJson, Long attractionId) {
        if (tagsJson == null || tagsJson.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return objectMapper.readValue(tagsJson, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            log.error("解析景点标签失败，景点ID: {}", attractionId, e);
            return new ArrayList<>();
        }
    }

    /**
     * 批量转换为响应DTO（含批量收藏状态查询）
     */
    private List<AttractionResponse> convertToResponseList(List<Attraction> attractions, Long userId) {
        Map<Long, String> cityNameMap = buildCityNameMap(attractions);
        Set<Long> favoritedIds = batchQueryFavoritedIds(userId, attractions);
        
        return attractions.stream()
                .map(attraction -> convertToResponse(attraction, favoritedIds, cityNameMap))
                .collect(Collectors.toList());
    }

    /**
     * 批量查询城市名称Map
     */
    private Map<Long, String> buildCityNameMap(List<Attraction> attractions) {
        Set<Long> cityIds = attractions.stream()
                .filter(a -> a.getCityId() != null)
                .map(Attraction::getCityId)
                .collect(Collectors.toSet());
        if (cityIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return cityMapper.selectBatchIds(cityIds).stream()
                .collect(Collectors.toMap(org.example.entity.City::getId, org.example.entity.City::getCityName));
    }

    /**
     * 批量查询收藏状态（解决N+1问题）
     */
    private Set<Long> batchQueryFavoritedIds(Long userId, List<Attraction> attractions) {
        if (userId == null || attractions.isEmpty()) {
            return Collections.emptySet();
        }
        Set<Long> attractionIds = attractions.stream().map(Attraction::getId).collect(Collectors.toSet());
        return favoriteService.batchGetFavoritedIds(userId, attractionIds);
    }

    /**
     * 智能拆分搜索：将关键词按每个位置两两拆分，尝试"城市名+景点名"组合匹配。
     * 例如"北京颐和园"拆分为("北京","颐和园")时，先找城市名含"北京"的城市，
     * 再在这些城市下找名称含"颐和园"的景点。
     */
    private IPage<Attraction> smartSplitSearch(String keyword, int pageNum, int pageSize) {
        // 收集所有候选景点（去重）
        Set<Long> seenIds = new LinkedHashSet<>();
        List<Attraction> candidates = new ArrayList<>();

        for (int i = 1; i < keyword.length(); i++) {
            String cityPart = keyword.substring(0, i);
            String attractionPart = keyword.substring(i);

            // 查找城市名匹配的城市
            List<org.example.entity.City> cities = cityMapper.selectList(
                    new LambdaQueryWrapper<org.example.entity.City>()
                            .like(org.example.entity.City::getCityName, cityPart));

            if (cities.isEmpty()) continue;

            List<Long> cityIds = cities.stream()
                    .map(org.example.entity.City::getId)
                    .collect(Collectors.toList());

            LambdaQueryWrapper<Attraction> w = new LambdaQueryWrapper<>();
            w.in(Attraction::getCityId, cityIds);
            if (!attractionPart.isEmpty()) {
                w.and(q -> q.like(Attraction::getName, attractionPart)
                        .or().like(Attraction::getDescription, attractionPart));
            }
            w.orderByDesc(Attraction::getCollectCount);

            List<Attraction> found = attractionMapper.selectList(w);
            for (Attraction a : found) {
                if (seenIds.add(a.getId())) {
                    candidates.add(a);
                }
            }
        }

        // 手动分页
        long total = candidates.size();
        int fromIndex = Math.min((pageNum - 1) * pageSize, candidates.size());
        int toIndex   = Math.min(fromIndex + pageSize, candidates.size());
        List<Attraction> pageRecords = candidates.subList(fromIndex, toIndex);

        Page<Attraction> result = new Page<>(pageNum, pageSize, total);
        result.setRecords(pageRecords);
        return result;
    }
}
