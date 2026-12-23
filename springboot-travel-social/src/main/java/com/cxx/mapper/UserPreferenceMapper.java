package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.UserPreference;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 用户旅行偏好快照 Mapper
 */
@Mapper
public interface UserPreferenceMapper extends BaseMapper<UserPreference> {

    /**
     * 查询用户在 blog 表中的游记地点列表（去重）
     */
    List<String> selectVisitedCitiesByUserId(@Param("userId") Long userId);

    /**
     * 查询用户最近一次游记的地点和时间
     */
    Map<String, Object> selectLastTripByUserId(@Param("userId") Long userId);

    /**
     * 统计用户在 blog 表中的高频标签（前5个）
     */
    List<String> selectTopTagsByUserId(@Param("userId") Long userId);

    /**
     * 查询用户在 hotel_order 中预订的城市列表
     */
    List<String> selectHotelCitiesByUserId(@Param("userId") Long userId);

    /**
     * 查询用户住宿偏好（高端住宿频率 = star>=4 订单数 / 总酒店订单数）
     */
    Map<String, Object> selectHotelPreferenceByUserId(@Param("userId") Long userId);

    /**
     * 查询用户 checkout_order 消费均价
     */
    Map<String, Object> selectSpendingLevelByUserId(@Param("userId") Long userId);

    /**
     * 查询用户点赞的游记（关联 blog）的高频标签
     */
    List<String> selectLikedBlogTopTagsByUserId(@Param("userId") Long userId);
}
