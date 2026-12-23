package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.ChatRecord;
import com.cxx.entity.ChatSession;
import com.cxx.mapper.ChatRecordMapper;
import com.cxx.mapper.ChatSessionMapper;
import com.cxx.service.ChatRecordService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatRecordServiceImpl implements ChatRecordService {

    private final ChatSessionMapper chatSessionMapper;
    private final ChatRecordMapper chatRecordMapper;

    @Override
    public Long createSession(String userId, String title) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setSessionTitle(title);
        chatSessionMapper.insert(session);
        return session.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRecord(Long sessionId, String userId, String content, String role) {
        ChatRecord record = new ChatRecord();
        record.setSessionId(sessionId);
        record.setUserId(userId);
        record.setMessageContent(content);
        record.setRole(role);
        chatRecordMapper.insert(record);

        // 更新会话的更新时间（触发数据库的ON UPDATE）
        ChatSession session = new ChatSession();
        session.setId(sessionId);
        session.setUpdateTime(null); // 由数据库自动更新
        chatSessionMapper.updateById(session);
    }

    @Override
    public List<ChatSession> getSessionsByUserId(String userId) {
        LambdaQueryWrapper<ChatSession> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatSession::getUserId, userId)
                .eq(ChatSession::getIsDeleted, 0)
                .orderByDesc(ChatSession::getUpdateTime);
        return chatSessionMapper.selectList(wrapper);
    }

    @Override
    public List<ChatRecord> getRecordsBySessionId(Long sessionId) {
        LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatRecord::getSessionId, sessionId)
                .eq(ChatRecord::getIsDeleted, 0)
                .orderByAsc(ChatRecord::getCreateTime);
        return chatRecordMapper.selectList(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSession(Long sessionId, String userId) {
        // 删除会话
        LambdaQueryWrapper<ChatSession> sessionWrapper = new LambdaQueryWrapper<>();
        sessionWrapper.eq(ChatSession::getId, sessionId)
                .eq(ChatSession::getUserId, userId);
        chatSessionMapper.delete(sessionWrapper);

        // 级联删除消息
        LambdaQueryWrapper<ChatRecord> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(ChatRecord::getSessionId, sessionId)
                .eq(ChatRecord::getUserId, userId);
        chatRecordMapper.delete(recordWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearSessionRecords(Long sessionId, String userId) {
        LambdaQueryWrapper<ChatRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChatRecord::getSessionId, sessionId)
                .eq(ChatRecord::getUserId, userId);
        chatRecordMapper.delete(wrapper);
    }

    @Override
    public void renameSession(Long sessionId, String userId, String title) {
        ChatSession session = new ChatSession();
        session.setId(sessionId);
        session.setSessionTitle(title);
        chatSessionMapper.updateById(session);
    }
}