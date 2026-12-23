package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.Itinerary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ItineraryMapper extends BaseMapper<Itinerary> {

    /**
     * 查询用户的行程列表（按创建时间倒序）
     */
    @Select("SELECT * FROM ai_itinerary WHERE user_id = #{userId} AND deleted = 0 ORDER BY create_time DESC")
    List<Itinerary> selectByUserId(Long userId);
}
