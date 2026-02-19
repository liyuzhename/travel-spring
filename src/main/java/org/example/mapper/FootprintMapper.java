package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.example.dto.FootprintResponse;
import org.example.entity.Footprint;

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
}
