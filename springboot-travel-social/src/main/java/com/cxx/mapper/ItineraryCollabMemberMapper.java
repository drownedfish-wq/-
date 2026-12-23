package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.ItineraryCollabMember;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 行程协作成员 Mapper
 */
@Mapper
public interface ItineraryCollabMemberMapper extends BaseMapper<ItineraryCollabMember> {

    @Select("SELECT * FROM itinerary_collab_member WHERE room_id = #{roomId} ORDER BY join_time ASC")
    List<ItineraryCollabMember> selectByRoomId(@Param("roomId") Long roomId);

    @Select("SELECT COUNT(1) FROM itinerary_collab_member WHERE room_id = #{roomId}")
    int countByRoomId(@Param("roomId") Long roomId);

    @Select("SELECT * FROM itinerary_collab_member WHERE room_id = #{roomId} AND user_id = #{userId} LIMIT 1")
    ItineraryCollabMember selectByRoomAndUser(@Param("roomId") Long roomId, @Param("userId") Long userId);

    @Update("UPDATE itinerary_collab_member SET preference_input = " +
            "CONCAT(IFNULL(preference_input,''), #{append}) " +
            "WHERE room_id = #{roomId} AND user_id = #{userId}")
    int appendPreference(@Param("roomId") Long roomId,
                         @Param("userId") Long userId,
                         @Param("append") String append);
}
