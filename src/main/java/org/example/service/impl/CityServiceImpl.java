package org.example.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.AttractionQueryRequest;
import org.example.dto.AttractionResponse;
import org.example.dto.CityResponse;
import org.example.exception.BusinessException;
import org.example.mapper.CityMapper;
import org.example.service.AttractionService;
import org.example.service.CityService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 城市服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CityServiceImpl implements CityService {
    
    private final CityMapper cityMapper;
    private final AttractionService attractionService;
    
    @Override
    public List<CityResponse> getHotCities(int limit) {
        log.info("获取热门城市列表，数量: {}", limit);
        
        if (limit <= 0 || limit > 100) {
            limit = 10; // 默认返回10个
        }
        
        List<CityResponse> cities = cityMapper.selectHotCities(limit);
        log.info("获取热门城市成功，数量: {}", cities.size());
        
        return cities;
    }
    
    @Override
    public List<CityResponse> searchCities(String keyword) {
        log.info("搜索城市，关键词: {}", keyword);
        
        if (keyword == null || keyword.trim().isEmpty()) {
            log.warn("搜索关键词为空");
            throw new BusinessException("搜索关键词不能为空");
        }
        
        List<CityResponse> cities = cityMapper.searchCities(keyword.trim());
        log.info("搜索城市成功，关键词: {}, 结果数量: {}", keyword, cities.size());
        
        return cities;
    }
    
    @Override
    public CityResponse getCityDetail(Long cityId) {
        log.info("获取城市详情，城市ID: {}", cityId);
        
        CityResponse city = cityMapper.selectCityDetailById(cityId);
        if (city == null) {
            log.warn("城市不存在，城市ID: {}", cityId);
            throw new BusinessException("城市不存在");
        }
        
        // 查询该城市下的景点列表（第一页，每页 20 条），便于前端展示「城市中的景点信息」
        AttractionQueryRequest req = new AttractionQueryRequest();
        req.setCityId(cityId);
        req.setPage(1);
        req.setSize(20);
        IPage<AttractionResponse> page = attractionService.queryAttractions(req, null);
        city.setAttractions(page.getRecords());
        
        log.info("获取城市详情成功，城市: {}, 景点数: {}", city.getCityName(), city.getAttractions().size());
        return city;
    }
    
    @Override
    public List<CityResponse> getAllCities() {
        log.info("获取所有城市列表");
        
        // 返回前100个热门城市
        List<CityResponse> cities = cityMapper.selectHotCities(100);
        log.info("获取所有城市成功，数量: {}", cities.size());
        
        return cities;
    }
}
