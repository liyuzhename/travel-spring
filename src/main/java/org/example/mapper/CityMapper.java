package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.dto.CityResponse;
import org.example.entity.City;

import java.util.List;

/**
 * 城市Mapper
 */
@Mapper
public interface CityMapper extends BaseMapper<City> {
    
    /**
     * 获取热门城市列表（带景点数量）
     * @param limit 返回数量
     * @return 热门城市列表
     */
    @Select("SELECT c.id, c.city_name, c.province, c.description, c.cover_image, c.hot_score, " +
            "COUNT(a.id) as attraction_count " +
            "FROM cities c " +
            "LEFT JOIN attractions a ON c.id = a.city_id AND a.deleted = 0 " +
            "WHERE c.deleted = 0 " +
            "GROUP BY c.id " +
            "ORDER BY c.hot_score DESC " +
            "LIMIT #{limit}")
    List<CityResponse> selectHotCities(int limit);
    
    /**
     * 搜索城市（模糊匹配）
     * @param keyword 关键词
     * @return 匹配的城市列表
     */
    @Select("SELECT c.id, c.city_name, c.province, c.description, c.cover_image, c.hot_score, " +
            "COUNT(a.id) as attraction_count " +
            "FROM cities c " +
            "LEFT JOIN attractions a ON c.id = a.city_id AND a.deleted = 0 " +
            "WHERE c.deleted = 0 AND (c.city_name LIKE CONCAT('%', #{keyword}, '%') " +
            "OR c.province LIKE CONCAT('%', #{keyword}, '%')) " +
            "GROUP BY c.id " +
            "ORDER BY c.hot_score DESC")
    List<CityResponse> searchCities(String keyword);
    
    /**
     * 获取城市详情（带景点数量）
     * @param cityId 城市ID
     * @return 城市详情
     */
    @Select("SELECT c.id, c.city_name, c.province, c.description, c.cover_image, c.hot_score, " +
            "COUNT(a.id) as attraction_count " +
            "FROM cities c " +
            "LEFT JOIN attractions a ON c.id = a.city_id AND a.deleted = 0 " +
            "WHERE c.id = #{cityId} AND c.deleted = 0 " +
            "GROUP BY c.id")
    CityResponse selectCityDetailById(Long cityId);
}
