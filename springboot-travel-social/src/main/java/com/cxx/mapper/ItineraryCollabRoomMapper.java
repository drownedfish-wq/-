package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.ItineraryCollabRoom;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 行程协作房间 Mapper
 */
@Mapper
public interface ItineraryCollabRoomMapper extends BaseMapper<ItineraryCollabRoom> {

    @Select("SELECT * FROM itinerary_collab_room WHERE invite_code = #{inviteCode} LIMIT 1")
    ItineraryCollabRoom selectByInviteCode(String inviteCode);
}
