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
        log.info("推荐景点，用户ID: {}, 城市ID: {}, 数量: {}", userId, cityId, limit);

        if (limit <= 0 || limit > 100) {
            limit = 10;
        }

        // ── 阶段一：收集用户偏好数据 ──────────────────────────────────────────
        List<String> prefTags = new ArrayList<>();         // 用户主动设置的偏好标签
        Map<String, Double> behaviorTagWeights = new HashMap<>(); // 行为标签 → 归一化频率权重
        Set<Long> historyIds  = new HashSet<>();           // 收藏 ∪ 足迹，用于过滤候选

        if (userId != null) {
            // 1. 明确偏好标签
            List<UserPreference> prefs = userPreferenceMapper.selectList(
                    new LambdaQueryWrapper<UserPreference>()
                            .eq(UserPreference::getUserId, userId)
                            .eq(UserPreference::getPreferenceType, "attraction_tag"));
            prefTags = prefs.stream().map(UserPreference::getPreferenceValue).collect(Collectors.toList());

            // 2. 收藏历史：加入过滤集合，并统计标签频率（收藏计 2 分，区分度更高）
            Map<String, Integer> tagFreq = new HashMap<>();
            List<Long> favList = favoriteMapper.selectAllAttractionIdsByUserId(userId);
            historyIds.addAll(favList);
            if (!favList.isEmpty()) {
                attractionMapper.selectBatchIds(favList).stream()
                        .flatMap(a -> parseTagsSafely(a.getTags(), a.getId()).stream())
                        .forEach(tag -> tagFreq.merge(tag, 2, Integer::sum));
            }

            // 3. 足迹历史：加入过滤集合，并统计标签频率（足迹计 1 分）
            List<Long> fpList = footprintMapper.selectAllAttractionIdsByUserId(userId);
            historyIds.addAll(fpList);
            if (!fpList.isEmpty()) {
                attractionMapper.selectBatchIds(fpList).stream()
                        .flatMap(a -> parseTagsSafely(a.getTags(), a.getId()).stream())
                        .forEach(tag -> tagFreq.merge(tag, 1, Integer::sum));
            }

            // 归一化：最高频标签权重 = 1.0，其余按比例缩放
            if (!tagFreq.isEmpty()) {
                double maxFreq = tagFreq.values().stream().mapToInt(i -> i).max().orElse(1);
                tagFreq.forEach((tag, cnt) -> behaviorTagWeights.put(tag, cnt / maxFreq));
            }

            log.info("偏好标签: {}, 行为加权标签(收藏+足迹): {}, 历史景点数: {}",
                    prefTags, behaviorTagWeights, historyIds.size());
        }

        // ── 阶段二：无个性化数据时直接返回热门榜 ────────────────────────────
        boolean hasPrefs    = !prefTags.isEmpty();
        boolean hasBehavior = !behaviorTagWeights.isEmpty();

        if (!hasPrefs && !hasBehavior) {
            log.info("无偏好标签也无行为数据，退化为热门推荐");
            return getHotAttractions(cityId, limit);
        }
        log.info("个性化推荐模式 — hasPrefs={}, hasBehavior={}", hasPrefs, hasBehavior);

        // ── 阶段三：获取全量候选景点（不加 LIMIT，不预排序）────────────────
        LambdaQueryWrapper<Attraction> candidateWrapper = new LambdaQueryWrapper<>();
        if (cityId != null) {
            candidateWrapper.eq(Attraction::getCityId, cityId);
        }
        if (!historyIds.isEmpty()) {
            candidateWrapper.notIn(Attraction::getId, historyIds);
        }
        List<Attraction> candidates = attractionMapper.selectList(candidateWrapper);

        if (candidates.isEmpty()) {
            log.info("候选景点为空，回退至全量热门推荐");
            return getHotAttractions(cityId, limit);
        }
        log.info("候选景点总数: {}", candidates.size());

        // ── 阶段四：两阶段排序 ────────────────────────────────────────────
        //   第一键：个性化得分（完全依赖偏好标签 + 收藏行为，不含 view_count）
        //   第二键（决平局）：rating 降序（不含 view_count/collectCount，避免测试积累污染）
        final List<String> finalPrefTags               = prefTags;
        final Map<String, Double> finalBehaviorWeights = behaviorTagWeights;
        final boolean onlyPrefs    = hasPrefs  && !hasBehavior;
        final boolean onlyBehavior = hasBehavior && !hasPrefs;

        List<Attraction> ranked = candidates.stream()
                .sorted(Comparator
                        .comparingDouble((Attraction a) -> {
                            double ps;
                            if (onlyPrefs) {
                                ps = computeAttractionScore(finalPrefTags, a);
                            } else if (onlyBehavior) {
                                ps = computeAttractionScoreWeighted(finalBehaviorWeights, a);
                            } else {
                                ps = computeAttractionScore(finalPrefTags, a) * 0.6
                                        + computeAttractionScoreWeighted(finalBehaviorWeights, a) * 0.4;
                            }
                            log.debug("打分[{}] tags={} | personalScore={}",
                                    a.getName(), a.getTags(), ps);
                            return -ps;
                        })
                        .thenComparingDouble(a ->
                                -(a.getRating() != null ? a.getRating().doubleValue() : 0.0)))
                .limit(limit)
                .collect(Collectors.toList());

        // 打印 Top-N 结果及其得分，方便验证
        ranked.forEach(a -> {
            double ps;
            if (onlyPrefs) {
                ps = computeAttractionScore(finalPrefTags, a);
            } else if (onlyBehavior) {
                ps = computeAttractionScoreWeighted(finalBehaviorWeights, a);
            } else {
                ps = computeAttractionScore(finalPrefTags, a) * 0.6
                        + computeAttractionScoreWeighted(finalBehaviorWeights, a) * 0.4;
            }
            log.info("Top推荐[{}] personalScore={}, rating={}", a.getName(), ps, a.getRating());
        });
        log.info("推荐Top{}名单: {}", limit,
                ranked.stream().map(Attraction::getName).collect(Collectors.toList()));
        return convertToResponseList(ranked, userId);
    }

    /**
     * 景点个性化得分：以景点自身的标签为基准，
     * 统计有多少比例的景点标签命中了用户的偏好/行为标签集合。
     *
     * <p>核心公式：命中景点标签数 / 景点标签总数，值域 [0, 1]。
     *
     * <p>分母用景点标签数而不是用户标签数，避免用户行为标签越多、
     * 每条景点得分反而越低的问题（即使景点完全匹配也只能得到 1/N 分）。
     *
     * <p>三层兜底：tags 精确子串匹配（1.0）→ 景点名称匹配（0.6）→ 景点描述匹配（0.3）。
     */
    private double computeAttractionScore(List<String> userTags, Attraction a) {
        if (userTags.isEmpty()) return 0.0;

        Set<String> userTagSet = new HashSet<>(userTags);
        List<String> aTags = parseTagsSafely(a.getTags(), a.getId());
        String name = a.getName() != null ? a.getName() : "";
        String desc = a.getDescription() != null ? a.getDescription() : "";

        // 以景点标签为基准：景点每个标签打一次分，最后除以景点标签数
        if (!aTags.isEmpty()) {
            double tagScore = 0.0;
            for (String aTag : aTags) {
                boolean hit = userTagSet.stream()
                        .anyMatch(uTag -> aTag.contains(uTag) || uTag.contains(aTag));
                if (hit) tagScore += 1.0;
            }
            double score = tagScore / aTags.size();
            if (score > 0) return score;
        }

        // 景点无标签或标签全未命中 → 降级到名称匹配（仅检查景点名称包含用户标签）
        if (!name.isEmpty()) {
            boolean nameHit = userTagSet.stream()
                    .anyMatch(uTag -> uTag.length() >= 2 && name.contains(uTag));
            if (nameHit) return 0.5;
        }

        // 最后兜底：描述匹配
        if (!desc.isEmpty()) {
            long descHits = userTagSet.stream().filter(desc::contains).count();
            if (descHits > 0) return 0.2 * descHits / userTagSet.size();
        }

        return 0.0;
    }

    /**
     * 行为标签加权评分：使用标签频率权重（收藏/足迹多次出现的标签权重更高）。
     *
     * <p>核心公式：Σ(命中景点标签对应的用户权重) / 景点标签总数，值域 [0, 1]。
     *
     * <p>相比 {@link #computeAttractionScore} 中每个标签等权重，此方法能区分
     * "用户多次收藏的偏好标签"和"仅偶尔出现的标签"，避免 "历史" 这类高频通用标签
     * 使所有景点得分趋同。
     *
     * @param tagWeights 用户行为标签 → 归一化权重（0~1）
     * @param a          候选景点
     * @return 加权个性化得分（0~1）
     */
    private double computeAttractionScoreWeighted(Map<String, Double> tagWeights, Attraction a) {
        if (tagWeights.isEmpty()) return 0.0;

        List<String> aTags = parseTagsSafely(a.getTags(), a.getId());
        String name = a.getName() != null ? a.getName() : "";
        String desc = a.getDescription() != null ? a.getDescription() : "";

        if (!aTags.isEmpty()) {
            double weightedScore = 0.0;
            for (String aTag : aTags) {
                double bestWeight = tagWeights.entrySet().stream()
                        .filter(e -> aTag.contains(e.getKey()) || e.getKey().contains(aTag))
                        .mapToDouble(Map.Entry::getValue)
                        .max()
                        .orElse(0.0);
                weightedScore += bestWeight;
            }
            double score = weightedScore / aTags.size();
            if (score > 0) return score;
        }

        // 名称匹配降级（仅景点名包含用户标签，且标签长度≥2）
        if (!name.isEmpty()) {
            double nameScore = tagWeights.entrySet().stream()
                    .filter(e -> e.getKey().length() >= 2 && name.contains(e.getKey()))
                    .mapToDouble(Map.Entry::getValue)
                    .max()
                    .orElse(0.0);
            if (nameScore > 0) return 0.5 * nameScore;
        }

        // 描述匹配降级
        if (!desc.isEmpty()) {
            double descScore = tagWeights.entrySet().stream()
                    .filter(e -> desc.contains(e.getKey()))
                    .mapToDouble(Map.Entry::getValue)
                    .sum();
            if (descScore > 0) return 0.2 * descScore / tagWeights.size();
        }

        return 0.0;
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

    @Override
    public List<String> getAvailableTags() {
        // 查询所有 tags 字段不为空的景点
        List<Attraction> attractions = attractionMapper.selectList(
                new LambdaQueryWrapper<Attraction>()
                        .isNotNull(Attraction::getTags)
                        .ne(Attraction::getTags, "")
                        .ne(Attraction::getTags, "[]")
                        .select(Attraction::getTags));

        // 解析每条记录的 JSON 数组，展平后去重排序
        List<String> tags = attractions.stream()
                .flatMap(a -> parseTagsSafely(a.getTags(), a.getId()).stream())
                .filter(t -> t != null && !t.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        log.info("获取可用标签列表，共 {} 个", tags.size());
        return tags;
    }
}
