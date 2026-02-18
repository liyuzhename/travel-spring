package org.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.entity.Attraction;

/**
 * 景点Mapper
 */
@Mapper
public interface AttractionMapper extends BaseMapper<Attraction> {
}
