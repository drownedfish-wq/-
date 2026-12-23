package com.cxx.service;

import com.cxx.entity.ItineraryCollabMessage;

import java.util.List;
import java.util.Map;

/**
 * 行程协作服务接口
 */
public interface ItineraryCollabService {

    /**
     * 创建协作房间
     *
     * @param creatorId   创建者用户ID
     * @param title       协作主题
     * @param destination 目的地
     * @param days        行程天数
     * @return roomId / inviteCode / expireAt
     */
    Map<String, Object> createRoom(Long creatorId, String title, String destination, Integer days);

    /**
     * 通过邀请码加入协作房间
     *
     * @param inviteCode 邀请码
     * @param userId     加入用户ID
     * @return roomId / title / members
     */
    Map<String, Object> joinRoom(String inviteCode, Long userId);

    /**
     * 获取房间详情
     *
     * @param roomId 房间ID
     * @return 房间详情
     */
    Map<String, Object> getRoomDetail(Long roomId);

    /**
     * 获取房间成员列表
     *
     * @param roomId 房间ID
     * @return 成员信息列表
     */
    List<Map<String, Object>> getMembers(Long roomId);

    /**
     * 发送协作消息（保存 + WebSocket 广播）
     *
     * @param roomId  房间ID
     * @param userId  发言用户ID
     * @param content 消息内容
     * @return 保存后的消息对象
     */
    ItineraryCollabMessage sendMessage(Long roomId, Long userId, String content);

    /**
     * 成员在协作房间中向 AI 发问
     *
     * @param roomId  房间ID
     * @param userId  发问用户ID
     * @param content 问题内容
     * @return AI 回复消息
     */
    ItineraryCollabMessage askAi(Long roomId, Long userId, String content);

    /**
     * 触发 AI 综合生成行程（仅 owner 可调用）
     *
     * @param roomId 房间ID
     * @param userId 请求者用户ID
     * @return 生成的行程信息
     */
    Map<String, Object> generateItinerary(Long roomId, Long userId);

    /**
     * 获取房间历史消息
     *
     * @param roomId 房间ID
     * @return 消息列表
     */
    List<ItineraryCollabMessage> getMessages(Long roomId);
}
