package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.dto.FootprintResponse;
import org.example.entity.Footprint;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@Mapper
public interface FootprintMapper extends BaseMapper<Footprint> {

    /**
     * 分页查询用户足迹列表（关联景点和城市）
     */
    @Select("SELECT fp.id, fp.user_id, fp.attraction_id, fp.visit_date, fp.notes, fp.is_public, fp.created_time, " +
            "u.nickname as user_nickname, " +
            "a.name as attraction_name, " +
            "JSON_UNQUOTE(JSON_EXTRACT(a.images, '$[0]')) as attraction_image, " +
            "c.city_name " +
            "FROM footprints fp " +
            "LEFT JOIN users u ON fp.user_id = u.id " +
            "LEFT JOIN attractions a ON fp.attraction_id = a.id " +
            "LEFT JOIN cities c ON a.city_id = c.id " +
            "WHERE fp.user_id = #{userId} " +
            "ORDER BY fp.created_time DESC")
    IPage<FootprintResponse> selectFootprintsByUserId(Page<FootprintResponse> page, @Param("userId") Long userId);

    /**
     * 分页查询某用户的公开足迹（用于他人查看）
     */
    @Select("SELECT fp.id, fp.user_id, fp.attraction_id, fp.visit_date, fp.notes, fp.is_public, fp.created_time, " +
            "u.nickname as user_nickname, " +
            "a.name as attraction_name, " +
            "JSON_UNQUOTE(JSON_EXTRACT(a.images, '$[0]')) as attraction_image, " +
            "c.city_name " +
            "FROM footprints fp " +
            "LEFT JOIN users u ON fp.user_id = u.id " +
            "LEFT JOIN attractions a ON fp.attraction_id = a.id " +
            "LEFT JOIN cities c ON a.city_id = c.id " +
            "WHERE fp.user_id = #{userId} AND fp.is_public = 1 " +
            "ORDER BY fp.created_time DESC")
    IPage<FootprintResponse> selectPublicFootprintsByUserId(Page<FootprintResponse> page, @Param("userId") Long userId);

    /**
     * 查询用户所有足迹景点ID（用于协同过滤行为历史）
     */
    @Select("SELECT DISTINCT attraction_id FROM footprints WHERE user_id = #{userId}")
    List<Long> selectAllAttractionIdsByUserId(@Param("userId") Long userId);

    /**
     * 查找与给定景点集合有交集的邻居用户ID（排除目标用户自身）
     */
    @Select("<script>" +
            "SELECT DISTINCT user_id FROM footprints " +
            "WHERE attraction_id IN " +
            "<foreach item='id' collection='attractionIds' open='(' separator=',' close=')'>#{id}</foreach>" +
            " AND user_id != #{excludeUserId}" +
            "</script>")
    List<Long> selectNeighborUserIdsByAttractionIds(@Param("attractionIds") Collection<Long> attractionIds,
                                                    @Param("excludeUserId") Long excludeUserId);

    /**
     * 统计给定用户集合对各候选景点的足迹次数（用于IBCF评分）
     * 返回 [{attraction_id, cnt}, ...]
     */
    @Select("<script>" +
            "SELECT attraction_id, COUNT(DISTINCT user_id) AS cnt FROM footprints " +
            "WHERE user_id IN " +
            "<foreach item='id' collection='userIds' open='(' separator=',' close=')'>#{id}</foreach>" +
            " AND attraction_id IN " +
            "<foreach item='id' collection='attractionIds' open='(' separator=',' close=')'>#{id}</foreach>" +
            " GROUP BY attraction_id" +
            "</script>")
    List<Map<String, Object>> countFootprintsByUsersAndAttractions(@Param("userIds") Collection<Long> userIds,
                                                                    @Param("attractionIds") Collection<Long> attractionIds);
}
