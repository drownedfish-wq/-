package com.cxx.controller;

import com.cxx.agent.ToolRegistry;
import com.cxx.dto.ChatRequest;
import com.cxx.dto.ChatResponse;
import com.cxx.entity.ChatRecord;
import com.cxx.entity.R;
import com.cxx.service.ChatRecordService;
import com.cxx.service.DeepSeekService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Agent 聊天控制器
 * 入口：POST /api/agent/chat
 *
 * 执行流程（function calling 闭环）：
 *   1. 组装 system + 历史 + user 消息 + 工具列表，调 DeepSeek
 *   2. 若返回 tool_calls → 执行工具 → 结果作为 tool 消息回灌 → 回到步骤 1
 *   3. 若返回普通文本 → 存记录 → 返回给前端
 *   4. 最多循环 4 次（防止死循环）
 *
 * 与 AIController 的区别：AIController 是「拼 prompt 单次调用」，AgentController 是「模型自主调工具多轮编排」。
 */
@Slf4j
@RestController
@RequestMapping("/api/agent")
@RequiredArgsConstructor
public class AgentController {

    private final DeepSeekService deepSeekService;
    private final ToolRegistry toolRegistry;
    private final ChatRecordService chatRecordService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 单次会话最大工具调用轮数，防止死循环 */
    private static final int MAX_TOOL_ROUNDS = 4;

    /** 单条历史消息回灌模型时的最大字符数，防止上下文膨胀 */
    private static final int MAX_HISTORY_MSG_CHARS = 400;

    /**
     * 多轮记忆：回灌给模型的历史对话轮数（一轮 = 用户问 + AI 答）。
     * 0 表示关闭历史上下文，退化为单轮问答。可用 agent.history-turns 覆盖。
     */
    @Value("${agent.history-turns:6}")
    private int historyTurns;

    private static final String AGENT_SYSTEM_PROMPT =
        "你是「步履不停」旅行小程序的智能旅行助手。你可以调用工具获取真实数据来回答用户问题。\n" +
        "使用工具的原则：\n" +
        "1. 用户提到预算、景点、天气、小众地点、周边服务、攻略经验时，主动调用对应工具获取真实数据\n" +
        "2. 不要编造数据，工具返回什么就用什么\n" +
        "3. 一次可以调用多个工具（并行），也可以串行调用（用前一个工具的结果决定下一个调用）\n" +
        "4. 拿到工具结果后，用自然、像真人聊天的中文总结给用户，别像模板\n" +
        "5. 如果用户的问题不需要工具就能回答（比如闲聊、常识），直接回答，不要为了调用而调用";

    /**
     * Agent 聊天接口（function calling 路径）
     * 请求体: { userId, sessionId?, message }
     * 返回:   { response, sessionId, toolCalls }
     */
    @PostMapping("/chat")
    public R agentChat(@RequestBody Map<String, Object> req) {
        try {
            String userId = strVal(req, "userId");
            String sessionIdStr = strVal(req, "sessionId");
            String message = strVal(req, "message");

            if (userId == null || userId.trim().isEmpty()) {
                return R.error("缺少 userId");
            }
            if (message == null || message.trim().isEmpty()) {
                return R.error("消息不能为空");
            }

            // 1. 处理 sessionId（复用现有会话机制）
            Long sessionId;
            if (sessionIdStr == null || sessionIdStr.trim().isEmpty()) {
                String title = message.length() > 20 ? message.substring(0, 20) + "..." : message;
                sessionId = chatRecordService.createSession(userId, title);
            } else {
                try {
                    sessionId = Long.parseLong(sessionIdStr);
                } catch (NumberFormatException e) {
                    return R.error("sessionId 格式错误");
                }
            }

            // 2. 保存用户消息
            chatRecordService.saveRecord(sessionId, userId, message, "user");

            // 3. 组装消息列表：system（含当前用户身份） + 多轮历史上下文 + 当前问题
            List<ChatRequest.Message> messages = new ArrayList<>();
            messages.add(new ChatRequest.Message("system", buildSystemPrompt(userId)));
            int historyCount = appendHistoryContext(messages, sessionId, message);
            messages.add(new ChatRequest.Message("user", message));

            // 4. 获取工具列表：按当前问题动态裁剪，降低模型的选择负担
            List<ChatRequest.Tool> tools = toolRegistry.getToolDefinitions(message);

            // 5. Agent 循环：调用 → 检测 tool_calls → 执行工具 → 回灌 → 再调用
            String finalReply = null;
            List<Map<String, Object>> toolCallLog = new ArrayList<>();  // 记录工具调用过程（回传前端展示）

            for (int round = 0; round < MAX_TOOL_ROUNDS; round++) {
                ChatResponse resp = deepSeekService.chatWithTools(messages, tools);
                if (resp == null || resp.getChoices() == null || resp.getChoices().isEmpty()) {
                    finalReply = "AI 服务暂时不可用，请稍后重试";
                    break;
                }

                ChatResponse.Choice choice = resp.getChoices().get(0);
                ChatResponse.Message aiMsg = choice.getMessage();
                if (aiMsg == null) {
                    finalReply = "未收到有效响应";
                    break;
                }

                // 情况 A：模型返回普通文本回复 → 结束循环
                if (aiMsg.getToolCalls() == null || aiMsg.getToolCalls().isEmpty()) {
                    finalReply = aiMsg.getContent();
                    break;
                }

                // 情况 B：模型返回 tool_calls → 执行工具
                // 先把 assistant 消息（含 tool_calls）加入消息列表
                // 注意：content 不能为 null，否则 @JsonInclude(NON_NULL) 会跳过该字段，
                // DeepSeek 会因 assistant 消息缺少 content 报 400 Bad Request
                ChatRequest.Message assistantMsg = new ChatRequest.Message();
                assistantMsg.setRole("assistant");
                String aiContent = aiMsg.getContent();
                assistantMsg.setContent(aiContent == null ? "" : aiContent);
                assistantMsg.setToolCalls(aiMsg.getToolCalls());
                messages.add(assistantMsg);

                // 逐个执行工具调用，结果作为 tool 消息回灌
                for (ChatRequest.ToolCall tc : aiMsg.getToolCalls()) {
                    String toolName = tc.getFunction().getName();
                    String argsJson = tc.getFunction().getArguments();

                    log.info("[Agent] round={} 调用工具 {} args={}", round, toolName, argsJson);

                    Map<String, Object> args;
                    try {
                        args = objectMapper.readValue(argsJson, Map.class);
                    } catch (Exception e) {
                        log.warn("[Agent] 工具参数解析失败，使用空参: {}", argsJson);
                        args = new HashMap<>();
                    }

                    long toolStart = System.currentTimeMillis();
                    String toolResult = toolRegistry.execute(toolName, args);
                    long toolCost = System.currentTimeMillis() - toolStart;

                    // 记录日志（回传前端展示"AI 正在查询..."，并附耗时便于观测）
                    Map<String, Object> logEntry = new HashMap<>();
                    logEntry.put("round", round);
                    logEntry.put("tool", toolName);
                    logEntry.put("args", args);
                    logEntry.put("costMs", toolCost);
                    toolCallLog.add(logEntry);

                    // 作为 role=tool 消息回灌
                    ChatRequest.Message toolMsg = new ChatRequest.Message();
                    toolMsg.setRole("tool");
                    toolMsg.setContent(toolResult);
                    toolMsg.setToolCallId(tc.getId());
                    messages.add(toolMsg);
                }
                // 循环回到顶部，带工具结果再调一次 DeepSeek
            }

            if (finalReply == null || finalReply.trim().isEmpty()) {
                finalReply = "抱歉，处理这个问题需要太多步骤了，能换个方式问一下吗？";
            }

            // 6. 保存 AI 回复
            chatRecordService.saveRecord(sessionId, userId, finalReply, "ai");

            // 7. 返回（含工具调用过程，前端可展示"AI 查询了预算、景点..."）
            Map<String, Object> data = new HashMap<>();
            data.put("response", finalReply);
            data.put("sessionId", sessionId);
            data.put("toolCalls", toolCallLog);
            data.put("historyCount", historyCount);
            data.put("toolCount", toolCallLog.size());
            log.info("[Agent] 完成 userId={} sessionId={} 历史消息{}条 工具调用{}次",
                    userId, sessionId, historyCount, toolCallLog.size());
            return R.success(data);

        } catch (Exception e) {
            log.error("Agent 聊天失败", e);
            return R.error("Agent 服务异常：" + e.getMessage());
        }
    }

    private String strVal(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : v.toString();
    }

    /**
     * 组装系统提示词，并把当前用户 ID 一并告知模型。
     *
     * <p>get_user_preference 工具需要 userId 参数，若不告知，模型只能靠猜或传 0，
     * 导致「按我的喜好推荐」永远拿不到画像。这里把身份作为事实注入上下文，
     * 模型调用该工具时就能带上正确的 userId。</p>
     */
    private String buildSystemPrompt(String userId) {
        return AGENT_SYSTEM_PROMPT
                + "\n\n当前用户ID：" + userId
                + "。调用 get_user_preference 工具时必须使用这个 userId。";
    }

    /**
     * 把会话内的历史对话回灌进消息列表，实现多轮记忆。
     *
     * <p>改造前这里只拼 system + 当前 user 消息，模型完全看不到上一轮说了什么，
     * 用户追问「那第三天呢」「换成两个人呢」时只能重新表述需求。此方法读取本会话
     * 的历史记录，取最近 historyTurns 轮注入上下文。</p>
     *
     * <p>处理细节：调用本方法前当前消息已被 saveRecord 落库，所以历史列表的最后
     * 一条就是本次提问，必须跳过，否则同一句话会重复出现两次。历史消息统一截断
     * 到 MAX_HISTORY_MSG_CHARS 字符，防止长对话把上下文窗口撑爆。</p>
     *
     * @param messages       待组装的消息列表（原地追加）
     * @param sessionId      会话ID
     * @param currentMessage 本次用户输入，用于排除重复落库的那条
     * @return 实际注入的历史消息条数
     */
    private int appendHistoryContext(List<ChatRequest.Message> messages, Long sessionId, String currentMessage) {
        if (historyTurns <= 0 || sessionId == null) {
            return 0;
        }
        try {
            List<ChatRecord> all = chatRecordService.getRecordsBySessionId(sessionId);
            if (all == null || all.isEmpty()) {
                return 0;
            }
            // 最后一条是当前提问，已单独加入消息列表，这里排除
            int end = all.size();
            ChatRecord tail = all.get(end - 1);
            if ("user".equals(tail.getRole())
                    && currentMessage != null
                    && currentMessage.equals(tail.getMessageContent())) {
                end--;
            }

            int start = Math.max(0, end - historyTurns * 2);
            int injected = 0;
            for (int i = start; i < end; i++) {
                ChatRecord r = all.get(i);
                String content = r.getMessageContent();
                if (content == null || content.trim().isEmpty()) {
                    continue;
                }
                String role = "ai".equals(r.getRole()) ? "assistant" : "user";
                if (content.length() > MAX_HISTORY_MSG_CHARS) {
                    content = content.substring(0, MAX_HISTORY_MSG_CHARS) + "...";
                }
                messages.add(new ChatRequest.Message(role, content));
                injected++;
            }
            return injected;
        } catch (Exception e) {
            // 历史上下文属于增强能力，失败时降级为单轮问答，不影响主流程
            log.warn("[Agent] 历史上下文加载失败，降级为单轮问答: {}", e.getMessage());
            return 0;
        }
    }

    // ==================== 会话 / 记录管理（复用 ChatRecordService）====================

    /** 创建会话：POST /api/agent/sessions {userId, title} */
    @PostMapping("/sessions")
    public R createSession(@RequestBody Map<String, Object> req) {
        try {
            String userId = strVal(req, "userId");
            if (userId == null || userId.trim().isEmpty()) {
                return R.error("缺少 userId");
            }
            String title = strVal(req, "title");
            if (title == null || title.trim().isEmpty()) {
                title = "新对话";
            }
            Long sessionId = chatRecordService.createSession(userId, title);
            Map<String, Object> data = new HashMap<>();
            data.put("sessionId", sessionId);
            return R.success(data);
        } catch (Exception e) {
            log.error("创建会话失败", e);
            return R.error("创建会话失败：" + e.getMessage());
        }
    }

    /** 查询会话列表：GET /api/agent/sessions/{userId} */
    @GetMapping("/sessions/{userId}")
    public R getSessions(@PathVariable String userId) {
        try {
            return R.success(chatRecordService.getSessionsByUserId(userId));
        } catch (Exception e) {
            log.error("查询会话列表失败", e);
            return R.error("查询会话失败：" + e.getMessage());
        }
    }

    /** 删除会话：DELETE /api/agent/sessions/{sessionId}/{userId} */
    @DeleteMapping("/sessions/{sessionId}/{userId}")
    public R deleteSession(@PathVariable Long sessionId, @PathVariable String userId) {
        try {
            chatRecordService.deleteSession(sessionId, userId);
            return R.success("会话删除成功");
        } catch (Exception e) {
            log.error("删除会话失败", e);
            return R.error("删除会话失败：" + e.getMessage());
        }
    }

    /** 重命名会话：PUT /api/agent/sessions/{sessionId}/rename {userId, title} */
    @PutMapping("/sessions/{sessionId}/rename")
    public R renameSession(@PathVariable Long sessionId, @RequestBody Map<String, Object> req) {
        try {
            String userId = strVal(req, "userId");
            String title = strVal(req, "title");
            if (title == null || title.trim().isEmpty()) {
                return R.error("标题不能为空");
            }
            chatRecordService.renameSession(sessionId, userId, title.trim());
            return R.success("重命名成功");
        } catch (Exception e) {
            log.error("重命名会话失败", e);
            return R.error("重命名失败：" + e.getMessage());
        }
    }

    /** 查询消息记录：GET /api/agent/records/{sessionId} */
    @GetMapping("/records/{sessionId}")
    public R getRecords(@PathVariable Long sessionId) {
        try {
            return R.success(chatRecordService.getRecordsBySessionId(sessionId));
        } catch (Exception e) {
            log.error("查询消息记录失败", e);
            return R.error("查询消息失败：" + e.getMessage());
        }
    }

    /** 清空消息：DELETE /api/agent/records/{sessionId}/{userId} */
    @DeleteMapping("/records/{sessionId}/{userId}")
    public R clearRecords(@PathVariable Long sessionId, @PathVariable String userId) {
        try {
            chatRecordService.clearSessionRecords(sessionId, userId);
            return R.success("消息清空成功");
        } catch (Exception e) {
            log.error("清空消息失败", e);
            return R.error("清空消息失败：" + e.getMessage());
        }
    }
}
