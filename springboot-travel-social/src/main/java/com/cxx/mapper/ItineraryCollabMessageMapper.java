package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.ItineraryCollabMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 行程协作消息 Mapper
 */
@Mapper
public interface ItineraryCollabMessageMapper extends BaseMapper<ItineraryCollabMessage> {

    @Select("SELECT * FROM itinerary_collab_message WHERE room_id = #{roomId} ORDER BY create_time ASC")
    List<ItineraryCollabMessage> selectByRoomId(@Param("roomId") Long roomId);
}
