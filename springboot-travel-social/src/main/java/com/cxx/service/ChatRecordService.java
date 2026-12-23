package com.cxx.service;

import com.cxx.entity.ChatRecord;
import com.cxx.entity.ChatSession;

import java.util.List;

public interface ChatRecordService {
    /**
     * 创建新会话
     * @param userId 用户ID
     * @param title 会话标题
     * @return 会话ID
     */
    Long createSession(String userId, String title);

    /**
     * 保存消息记录
     * @param sessionId 会话ID
     * @param userId 用户ID
     * @param content 消息内容
     * @param role 角色(user/ai)
     */
    void saveRecord(Long sessionId, String userId, String content, String role);

    /**
     * 根据用户ID查询会话列表
     * @param userId 用户ID
     * @return 会话列表
     */
    List<ChatSession> getSessionsByUserId(String userId);

    /**
     * 根据会话ID查询消息记录
     * @param sessionId 会话ID
     * @return 消息列表
     */
    List<ChatRecord> getRecordsBySessionId(Long sessionId);

    /**
     * 删除会话（级联删除消息）
     * @param sessionId 会话ID
     * @param userId 用户ID
     */
    void deleteSession(Long sessionId, String userId);

    /**
     * 清空会话内的消息
     * @param sessionId 会话ID
     * @param userId 用户ID
     */
    void clearSessionRecords(Long sessionId, String userId);

    /**
     * 重命名会话
     * @param sessionId 会话ID
     * @param userId 用户ID
     * @param title 新标题
     */
    void renameSession(Long sessionId, String userId, String title);
}
