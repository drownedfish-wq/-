package com.cxx.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.cxx.component.WebSocketServer;
import com.cxx.entity.*;
import com.cxx.mapper.*;
import com.cxx.service.DeepSeekService;
import com.cxx.service.ItineraryCollabService;
import com.cxx.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * 行程协作服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ItineraryCollabServiceImpl implements ItineraryCollabService {

    private final ItineraryCollabRoomMapper   roomMapper;
    private final ItineraryCollabMemberMapper memberMapper;
    private final ItineraryCollabMessageMapper messageMapper;
    private final ItineraryMapper             itineraryMapper;
    private final UserService                 userService;
    private final DeepSeekService             deepSeekService;

    /** 邀请码字符表（去除易混淆字符 0/O/1/I/L） */
    private static final String CODE_CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final Random RANDOM = new Random();

    // ===================== 创建房间 =====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createRoom(Long creatorId, String title, String destination, Integer days) {
        if (creatorId == null) {
            throw new RuntimeException("创建人不能为空");
        }

        // 查询创建者信息
        User creator = userService.getById(creatorId);
        if (creator == null) {
            throw new RuntimeException("创建人不存在，请重新登录后再试");
        }

        // 生成唯一邀请码
        String inviteCode = generateUniqueCode();

        // 过期时间：24 小时后
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.HOUR_OF_DAY, 24);
        Date expireAt = cal.getTime();

        // 创建房间
        ItineraryCollabRoom room = new ItineraryCollabRoom();
        room.setCreatorId(creatorId);
        String normalizedTitle = title != null ? title.trim() : "";
        room.setTitle(!normalizedTitle.isEmpty() ? normalizedTitle : (destination != null ? destination + "之旅" : "协作行程规划"));
        room.setDestination(destination);
        room.setDays(days != null ? days : 3);
        room.setMaxMembers(10);
        room.setStatus(1);
        room.setInviteCode(inviteCode);
        room.setExpireAt(expireAt);
        roomMapper.insert(room);

        // 将创建者设为 owner 成员
        addMember(room.getId(), creator, "owner");

        // 发系统消息：房间创建
        sendSystemMessage(room.getId(),
                (creator != null ? creator.getUsername() : "用户") + " 创建了协作规划房间");

        return buildRoomPayload(room);
    }

    // ===================== 加入房间 =====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> joinRoom(String inviteCode, Long userId) {
        if (inviteCode == null || inviteCode.trim().isEmpty()) {
            throw new RuntimeException("邀请码不能为空");
        }
        User user = userService.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在，请重新登录后再试");
        }

        ItineraryCollabRoom room = roomMapper.selectByInviteCode(inviteCode.toUpperCase());
        if (room == null) {
            throw new RuntimeException("邀请码不存在或已失效");
        }
        if (room.getStatus() == 3) {
            throw new RuntimeException("该协作房间已结束");
        }
        if (new Date().after(room.getExpireAt())) {
            throw new RuntimeException("邀请码已过期");
        }
        // 是否已在房间内
        ItineraryCollabMember existing = memberMapper.selectByRoomAndUser(room.getId(), userId);
        if (existing == null) {
            int count = memberMapper.countByRoomId(room.getId());
            if (count >= room.getMaxMembers()) {
                throw new RuntimeException("房间成员已满");
            }
            addMember(room.getId(), user, "member");

            // 系统消息 + WebSocket 广播
            String nickname = user != null ? user.getUsername() : "新用户";
            sendSystemMessage(room.getId(), nickname + " 加入了协作规划");
            broadcastCollabJoin(room.getId(), userId, nickname,
                    user != null ? user.getAvatar() : null);
        }

        List<Map<String, Object>> members = getMembers(room.getId());
        Map<String, Object> result = buildRoomPayload(room);
        result.put("members", members);
        return result;
    }

    // ===================== 获取房间详情 =====================

    @Override
    public Map<String, Object> getRoomDetail(Long roomId) {
        ItineraryCollabRoom room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new RuntimeException("房间不存在");
        }
        return buildRoomPayload(room);
    }

    // ===================== 获取成员 =====================

    @Override
    public List<Map<String, Object>> getMembers(Long roomId) {
        return memberMapper.selectByRoomId(roomId).stream().map(m -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("userId",   m.getUserId());
            item.put("nickname", m.getNickname());
            item.put("avatar",   m.getAvatar());
            item.put("role",     m.getRole());
            item.put("joinTime", m.getJoinTime());
            return item;
        }).collect(Collectors.toList());
    }

    // ===================== 发送消息 =====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ItineraryCollabMessage sendMessage(Long roomId, Long userId, String content) {
        ItineraryCollabRoom room = validateRoom(roomId);
        ItineraryCollabMember member = validateMember(roomId, userId);
        ItineraryCollabMessage msg = saveUserMessage(room, member, content);
        broadcastCollabMessage(roomId, msg);
        return msg;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ItineraryCollabMessage askAi(Long roomId, Long userId, String content) {
        ItineraryCollabRoom room = validateRoom(roomId);
        ItineraryCollabMember member = validateMember(roomId, userId);
        ItineraryCollabMessage userMsg = saveUserMessage(room, member, content);
        broadcastCollabMessage(roomId, userMsg);

        String aiContent = deepSeekService.chat(
                "你是多人旅行协作房间里的 AI 旅行助手。请用自然、像真人交流的中文回复，不要模板化，不要每句都很工整。"
                        + "先回应用户当前问题，再结合房间里其他成员偏好给出有用建议。"
                        + "如果信息还不够，就温和地追问 1 到 2 个最关键的问题。",
                buildRoomChatPrompt(room, member, content)
        );

        ItineraryCollabMessage aiMsg = new ItineraryCollabMessage();
        aiMsg.setRoomId(roomId);
        aiMsg.setUserId(0L);
        aiMsg.setRole("ai");
        aiMsg.setContent(aiContent);
        aiMsg.setMsgType("ai-chat");
        aiMsg.setNickname("AI助手");
        messageMapper.insert(aiMsg);
        broadcastCollabMessage(roomId, aiMsg);
        return aiMsg;
    }

    // ===================== AI 生成行程 =====================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> generateItinerary(Long roomId, Long userId) {
        ItineraryCollabRoom room = roomMapper.selectById(roomId);
        if (room == null) {
            throw new RuntimeException("房间不存在");
        }
        // 权限校验：只有 owner 才能触发
        ItineraryCollabMember reqMember = memberMapper.selectByRoomAndUser(roomId, userId);
        if (reqMember == null || !"owner".equals(reqMember.getRole())) {
            throw new RuntimeException("只有房间创建者才能生成行程");
        }

        // 构建综合 Prompt
        List<ItineraryCollabMember> members = memberMapper.selectByRoomId(roomId);
        String prompt = buildCollabPrompt(room, members);

        // 系统消息：正在生成
        sendSystemMessage(roomId, "AI 正在综合所有成员偏好生成行程，请稍候...");

        // 调用 AI
        String aiContent = deepSeekService.chat(
                "你是一个专业的旅行规划师，请用中文回复，行程结构清晰，按天数分段展示。",
                prompt);

        // 保存 AI 消息
        ItineraryCollabMessage aiMsg = new ItineraryCollabMessage();
        aiMsg.setRoomId(roomId);
        aiMsg.setUserId(0L);
        aiMsg.setRole("ai");
        aiMsg.setContent(aiContent);
        aiMsg.setMsgType("ai-plan");
        aiMsg.setNickname("AI助手");
        messageMapper.insert(aiMsg);

        // 保存到 ai_itinerary 表
        Itinerary itinerary = new Itinerary();
        itinerary.setUserId(userId);
        itinerary.setTitle(room.getTitle());
        itinerary.setDestination(room.getDestination());
        itinerary.setDays(room.getDays());
        itinerary.setContent(aiContent);
        itinerary.setCollabRoomId(roomId);
        itinerary.setIsCollab(1);
        String contributorIds = members.stream()
                .map(m -> String.valueOf(m.getUserId()))
                .collect(Collectors.joining(",", "[", "]"));
        itinerary.setContributors(contributorIds);
        itineraryMapper.insert(itinerary);

        // 更新房间状态
        ItineraryCollabRoom update = new ItineraryCollabRoom();
        update.setId(roomId);
        update.setStatus(2);
        update.setItineraryId(itinerary.getId());
        roomMapper.updateById(update);

        // WebSocket 广播 AI 行程结果
        broadcastCollabPlan(roomId, itinerary.getId(), aiContent);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("itineraryId", itinerary.getId());
        result.put("content",     aiContent);
        return result;
    }

    // ===================== 获取历史消息 =====================

    @Override
    public List<ItineraryCollabMessage> getMessages(Long roomId) {
        return messageMapper.selectByRoomId(roomId);
    }

    // ===================== 私有工具方法 =====================

    /** 生成唯一邀请码（最多重试5次） */
    private String generateUniqueCode() {
        for (int attempt = 0; attempt < 5; attempt++) {
            String code = IntStream.range(0, 6)
                    .mapToObj(i -> String.valueOf(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length()))))
                    .collect(Collectors.joining());
            if (roomMapper.selectByInviteCode(code) == null) {
                return code;
            }
        }
        throw new RuntimeException("邀请码生成失败，请重试");
    }

    private Map<String, Object> buildRoomPayload(ItineraryCollabRoom room) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("roomId", room.getId());
        result.put("inviteCode", room.getInviteCode());
        result.put("itineraryId", room.getItineraryId());
        result.put("creatorId", room.getCreatorId());
        result.put("title", room.getTitle());
        result.put("destination", room.getDestination());
        result.put("days", room.getDays());
        result.put("maxMembers", room.getMaxMembers());
        result.put("status", room.getStatus());
        result.put("expireAt", room.getExpireAt());
        return result;
    }

    private ItineraryCollabRoom validateRoom(Long roomId) {
        ItineraryCollabRoom room = roomMapper.selectById(roomId);
        if (room == null || room.getStatus() == 3) {
            throw new RuntimeException("房间不存在或已结束");
        }
        return room;
    }

    private ItineraryCollabMember validateMember(Long roomId, Long userId) {
        ItineraryCollabMember member = memberMapper.selectByRoomAndUser(roomId, userId);
        if (member == null) {
            throw new RuntimeException("您不在该协作房间内");
        }
        return member;
    }

    private ItineraryCollabMessage saveUserMessage(ItineraryCollabRoom room, ItineraryCollabMember member, String content) {
        String normalizedContent = content == null ? "" : content.trim();
        if (normalizedContent.isEmpty()) {
            throw new RuntimeException("消息内容不能为空");
        }

        ItineraryCollabMessage msg = new ItineraryCollabMessage();
        msg.setRoomId(room.getId());
        msg.setUserId(member.getUserId());
        msg.setRole("user");
        msg.setContent(normalizedContent);
        msg.setMsgType("text");
        msg.setNickname(member.getNickname());
        msg.setAvatar(member.getAvatar());
        messageMapper.insert(msg);
        memberMapper.appendPreference(room.getId(), member.getUserId(), "\n" + normalizedContent);
        return msg;
    }

    /** 添加成员快照 */
    private void addMember(Long roomId, User user, String role) {
        ItineraryCollabMember member = new ItineraryCollabMember();
        member.setRoomId(roomId);
        member.setUserId(user != null ? user.getId() : 0L);
        member.setRole(role);
        member.setNickname(user != null ? user.getUsername() : "匿名用户");
        member.setAvatar(user != null ? user.getAvatar() : null);
        memberMapper.insert(member);
    }

    /** 发送系统消息（仅入库，不广播） */
    private void sendSystemMessage(Long roomId, String content) {
        ItineraryCollabMessage sysMsg = new ItineraryCollabMessage();
        sysMsg.setRoomId(roomId);
        sysMsg.setUserId(0L);
        sysMsg.setRole("system");
        sysMsg.setContent(content);
        sysMsg.setMsgType("system");
        sysMsg.setNickname("系统");
        messageMapper.insert(sysMsg);
    }

    /** 构建多人综合行程 Prompt */
    private String buildCollabPrompt(ItineraryCollabRoom room, List<ItineraryCollabMember> members) {
        StringBuilder sb = new StringBuilder();
        sb.append("请为以下 ").append(members.size()).append(" 位旅行者规划");
        if (room.getDestination() != null) sb.append(room.getDestination());
        sb.append(" ").append(room.getDays()).append(" 天行程：\n\n");
        for (int i = 0; i < members.size(); i++) {
            ItineraryCollabMember m = members.get(i);
            sb.append("旅行者").append(i + 1).append("（").append(m.getNickname()).append("）：");
            String pref = m.getPreferenceInput();
            if (pref != null && !pref.trim().isEmpty()) {
                sb.append(pref.trim());
            } else {
                sb.append("无特别要求");
            }
            sb.append("\n");
        }
        sb.append("\n请综合所有人的需求，生成一个大家都满意的行程方案，");
        sb.append("注意平衡各人偏好，按天数分段，每天包含景点/餐饮/住宿建议。");
        return sb.toString();
    }

    private String buildRoomChatPrompt(ItineraryCollabRoom room, ItineraryCollabMember asker, String content) {
        List<ItineraryCollabMember> members = memberMapper.selectByRoomId(room.getId());
        List<ItineraryCollabMessage> messages = messageMapper.selectByRoomId(room.getId());

        StringBuilder sb = new StringBuilder();
        sb.append("当前是一个多人协作旅行房间。\n");
        sb.append("房间名称：").append(room.getTitle()).append("\n");
        if (room.getDestination() != null && !room.getDestination().trim().isEmpty()) {
            sb.append("目的地：").append(room.getDestination()).append("\n");
        }
        sb.append("计划天数：").append(room.getDays()).append(" 天\n\n");

        sb.append("房间成员偏好摘要：\n");
        for (ItineraryCollabMember member : members) {
            sb.append("- ").append(member.getNickname()).append("：");
            String pref = member.getPreferenceInput();
            if (pref == null || pref.trim().isEmpty()) {
                sb.append("暂时还没有明确偏好");
            } else {
                sb.append(pref.trim());
            }
            sb.append("\n");
        }

        sb.append("\n最近聊天记录：\n");
        int fromIndex = Math.max(0, messages.size() - 8);
        for (int i = fromIndex; i < messages.size(); i++) {
            ItineraryCollabMessage message = messages.get(i);
            String speaker = "ai".equals(message.getRole()) ? "AI" : (message.getNickname() == null ? "成员" : message.getNickname());
            sb.append(speaker).append("：").append(message.getContent()).append("\n");
        }

        sb.append("\n当前提问人：").append(asker.getNickname()).append("\n");
        sb.append("当前问题：").append(content == null ? "" : content.trim()).append("\n\n");
        sb.append("请直接回答当前问题，同时适度参考其他成员的偏好，让回复既实用又像正常聊天。");
        return sb.toString();
    }

    /** WebSocket 广播：新成员加入 */
    private void broadcastCollabJoin(Long roomId, Long userId, String nickname, String avatar) {
        JSONObject payload = new JSONObject();
        payload.set("type",     "collab_join");
        payload.set("roomId",   roomId);
        JSONObject user = new JSONObject();
        user.set("userId",   userId);
        user.set("nickname", nickname);
        user.set("avatar",   avatar);
        payload.set("user", user);
        broadcastToRoom(roomId, JSONUtil.toJsonStr(payload));
    }

    /** WebSocket 广播：用户消息 */
    private void broadcastCollabMessage(Long roomId, ItineraryCollabMessage msg) {
        JSONObject payload = new JSONObject();
        payload.set("type",   "collab_msg");
        payload.set("roomId", roomId);
        JSONObject msgObj = new JSONObject();
        msgObj.set("id",         msg.getId());
        msgObj.set("userId",     msg.getUserId());
        msgObj.set("nickname",   msg.getNickname());
        msgObj.set("avatar",     msg.getAvatar());
        msgObj.set("content",    msg.getContent());
        msgObj.set("createTime", msg.getCreateTime());
        payload.set("msg", msgObj);
        broadcastToRoom(roomId, JSONUtil.toJsonStr(payload));
    }

    /** WebSocket 广播：AI 行程生成完成 */
    private void broadcastCollabPlan(Long roomId, Long itineraryId, String content) {
        JSONObject payload = new JSONObject();
        payload.set("type",        "collab_plan");
        payload.set("roomId",      roomId);
        payload.set("itineraryId", itineraryId);
        payload.set("content",     content);
        broadcastToRoom(roomId, JSONUtil.toJsonStr(payload));
    }

    /** 向房间内所有在线成员广播 WebSocket 消息 */
    private void broadcastToRoom(Long roomId, String message) {
        try {
            List<ItineraryCollabMember> members = memberMapper.selectByRoomId(roomId);
            for (ItineraryCollabMember m : members) {
                // WebSocketServer 以 username 作为 key，此处用 userId 字符串匹配
                String key = String.valueOf(m.getUserId());
                javax.websocket.Session session = WebSocketServer.sessionMap.get(key);
                if (session != null && session.isOpen()) {
                    try {
                        session.getBasicRemote().sendText(message);
                    } catch (Exception e) {
                        log.warn("协作广播失败, userId={}", m.getUserId(), e);
                    }
                }
            }
        } catch (Exception e) {
            log.error("broadcastToRoom 异常, roomId={}", roomId, e);
        }
    }
}
