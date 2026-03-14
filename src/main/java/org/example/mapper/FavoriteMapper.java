package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.dto.FavoriteResponse;
import org.example.entity.Favorite;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 收藏Mapper
 */
@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
    
    /**
     * 分页查询用户收藏列表（关联景点和城市信息）
     * @param page 分页参数
     * @param userId 用户ID
     * @return 收藏列表
     */
    @Select("SELECT f.id, f.user_id, f.attraction_id, f.created_time, " +
            "a.name as attraction_name, " +
            "JSON_UNQUOTE(JSON_EXTRACT(a.images, '$[0]')) as attraction_image, " +
            "c.city_name " +
            "FROM favorites f " +
            "LEFT JOIN attractions a ON f.attraction_id = a.id " +
            "LEFT JOIN cities c ON a.city_id = c.id " +
            "WHERE f.user_id = #{userId} " +
            "ORDER BY f.created_time DESC")
    IPage<FavoriteResponse> selectFavoritesByUserId(Page<FavoriteResponse> page, @Param("userId") Long userId);

    /**
     * 批量查询用户已收藏的景点ID集合
     * @param userId 用户ID
     * @param attractionIds 景点ID集合
     * @return 已收藏的景点ID集合
     */
    @Select("<script>" +
            "SELECT attraction_id FROM favorites " +
            "WHERE user_id = #{userId} " +
            "AND attraction_id IN " +
            "<foreach item='id' collection='attractionIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    Set<Long> selectFavoritedAttractionIds(@Param("userId") Long userId,
                                           @Param("attractionIds") Collection<Long> attractionIds);

    /**
     * 查询用户所有已收藏的景点ID（用于协同过滤行为历史）
     */
    @Select("SELECT DISTINCT attraction_id FROM favorites WHERE user_id = #{userId}")
    List<Long> selectAllAttractionIdsByUserId(@Param("userId") Long userId);

    /**
     * 查找与给定景点集合有交集的邻居用户ID（排除目标用户自身）
     */
    @Select("<script>" +
            "SELECT DISTINCT user_id FROM favorites " +
            "WHERE attraction_id IN " +
            "<foreach item='id' collection='attractionIds' open='(' separator=',' close=')'>#{id}</foreach>" +
            " AND user_id != #{excludeUserId}" +
            "</script>")
    List<Long> selectNeighborUserIdsByAttractionIds(@Param("attractionIds") Collection<Long> attractionIds,
                                                    @Param("excludeUserId") Long excludeUserId);

    /**
     * 统计给定用户集合对各候选景点的收藏次数（用于IBCF评分）
     * 返回 [{attraction_id, cnt}, ...]
     */
    @Select("<script>" +
            "SELECT attraction_id, COUNT(DISTINCT user_id) AS cnt FROM favorites " +
            "WHERE user_id IN " +
            "<foreach item='id' collection='userIds' open='(' separator=',' close=')'>#{id}</foreach>" +
            " AND attraction_id IN " +
            "<foreach item='id' collection='attractionIds' open='(' separator=',' close=')'>#{id}</foreach>" +
            " GROUP BY attraction_id" +
            "</script>")
    List<Map<String, Object>> countFavoritesByUsersAndAttractions(@Param("userIds") Collection<Long> userIds,
                                                                   @Param("attractionIds") Collection<Long> attractionIds);
}
