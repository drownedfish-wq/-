package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.ChatRecord;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ChatRecordMapper extends BaseMapper<ChatRecord> {
    // 根据会话ID查询消息记录（按创建时间正序）
    List<ChatRecord> selectBySessionId(Long sessionId);
}