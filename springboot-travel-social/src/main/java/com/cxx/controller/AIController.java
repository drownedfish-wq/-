package com.cxx.controller;

import com.cxx.entity.ChatRecord;
import com.cxx.entity.ChatSession;
import com.cxx.service.BlogService;
import com.cxx.service.ChatRecordService;
import com.cxx.service.DeepSeekService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI聊天控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private static final String DEFAULT_CHAT_SYSTEM_PROMPT =
            "你是一位懂旅行、也很会沟通的中文助手。回答请像真人正常聊天，不要太模板化，"
                    + "可以有一点自然的语气衔接，但内容要准确、具体、可信，建议尽量说到点子上。";

    private final DeepSeekService deepSeekService;
    private final ChatRecordService chatRecordService;
    private final BlogService blogService;

    /**
     * 简单聊天接口（带用户ID和会话ID）
     * @param request 请求参数（userId, sessionId, message）
     * @return 聊天结果
     */
    @PostMapping("/simple-chat")
    public ResponseEntity<Map<String, Object>> simpleChat(@RequestBody Map<String, Object> request) {
        try {
            if (request == null || request.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false, "error", "请求体不能为空", "timestamp", System.currentTimeMillis()));
            }
            String userId = strVal(request, "userId");
            String sessionIdStr = strVal(request, "sessionId");
            String message = strVal(request, "message");

            // 校验用户ID
            if (userId == null || userId.trim().isEmpty()) {
                log.warn("请求中缺少userId字段");
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "请求中必须包含userId字段",
                        "timestamp", System.currentTimeMillis()
                ));
            }

            // 校验消息内容
            if (message == null) {
                log.warn("请求中缺少message字段，userId: {}", userId);
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "请求中必须包含message字段",
                        "timestamp", System.currentTimeMillis()
                ));
            }

            if (message.trim().isEmpty()) {
                log.warn("收到空的AI请求，userId: {}", userId);
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "消息内容不能为空",
                        "timestamp", System.currentTimeMillis()
                ));
            }

            // 限制消息长度
            if (message.length() > 4000) {
                log.warn("消息过长，userId: {}, 长度: {}", userId, message.length());
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "消息过长，请限制在4000字符以内",
                        "timestamp", System.currentTimeMillis()
                ));
            }

            // 处理会话ID
            Long sessionId;
            if (sessionIdStr == null || sessionIdStr.trim().isEmpty()) {
                // 创建新会话，标题为消息前20个字符
                String title = message.length() > 20 ? message.substring(0, 20) + "..." : message;
                sessionId = chatRecordService.createSession(userId, title);
                log.info("创建新会话，userId: {}, sessionId: {}, title: {}", userId, sessionId, title);
            } else {
                try {
                    sessionId = Long.parseLong(sessionIdStr);
                } catch (NumberFormatException e) {
                    log.warn("sessionId格式错误，userId: {}, sessionIdStr: {}", userId, sessionIdStr);
                    return ResponseEntity.badRequest().body(Map.of(
                            "success", false,
                            "error", "sessionId格式错误，必须为数字",
                            "timestamp", System.currentTimeMillis()
                    ));
                }
            }

            log.info("收到AI请求，userId: {}, sessionId: {}, 消息长度: {}", userId, sessionId, message.length());

            // 调用AI服务
            String response = deepSeekService.chat(userId, sessionId, message);

            // 检查是否为DeepSeek API错误（以ERROR:开头）
            if (response != null && response.startsWith("ERROR:DEEPSEEK_401")) {
                log.error("DeepSeek API Key无效或过期，userId: {}", userId);
                return ResponseEntity.ok(Map.of(
                        "success", false,
                        "error", "AI服务API Key无效或已过期，请联系管理员更新配置",
                        "errorCode", "DEEPSEEK_401",
                        "timestamp", System.currentTimeMillis()
                ));
            }
            if (response != null && response.startsWith("ERROR:API_HTTP_")) {
                log.error("DeepSeek API HTTP错误，userId: {}, response: {}", userId, response);
                return ResponseEntity.ok(Map.of(
                        "success", false,
                        "error", "AI服务暂时不可用，请稍后重试",
                        "errorCode", response,
                        "timestamp", System.currentTimeMillis()
                ));
            }
            if (response != null && response.startsWith("ERROR:API_EXCEPTION:")) {
                log.error("DeepSeek API异常，userId: {}, response: {}", userId, response);
                return ResponseEntity.ok(Map.of(
                        "success", false,
                        "error", "AI服务请求异常，请稍后重试",
                        "errorCode", "API_EXCEPTION",
                        "timestamp", System.currentTimeMillis()
                ));
            }

            // 返回成功结果
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "response", response,
                    "sessionId", sessionId,
                    "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("处理AI简单聊天请求失败", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", "服务器内部错误: " + (e.getMessage() != null ? e.getMessage() : "未知错误"),
                    "timestamp", System.currentTimeMillis()
            ));
        }
    }

    /**
     * 通用聊天接口（带系统提示）
     * @param request 请求参数（userId, sessionId, systemPrompt, message）
     * @return 聊天结果
     */
    @PostMapping("/chat")
    public ResponseEntity<Map<String, Object>> chat(@RequestBody Map<String, Object> request) {
        try {
            if (request == null || request.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false, "error", "请求体不能为空", "timestamp", System.currentTimeMillis()));
            }
            String userId = strVal(request, "userId");
            String sessionIdStr = strVal(request, "sessionId");
            String systemPrompt = strVal(request, "systemPrompt");
            String message = strVal(request, "message");

            // 校验用户ID
            if (userId == null || userId.trim().isEmpty()) {
                log.warn("请求中缺少userId字段");
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "请求中必须包含userId字段",
                        "timestamp", System.currentTimeMillis()
                ));
            }

            // 校验消息内容
            if (message == null || message.trim().isEmpty()) {
                log.warn("消息内容为空，userId: {}", userId);
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "消息内容不能为空",
                        "timestamp", System.currentTimeMillis()
                ));
            }

            // 限制消息长度
            if (message.length() > 4000) {
                log.warn("消息过长，userId: {}, 长度: {}", userId, message.length());
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "消息过长，请限制在4000字符以内",
                        "timestamp", System.currentTimeMillis()
                ));
            }

            // 处理会话ID
            Long sessionId;
            if (sessionIdStr == null || sessionIdStr.trim().isEmpty()) {
                String title = message.length() > 20 ? message.substring(0, 20) + "..." : message;
                sessionId = chatRecordService.createSession(userId, title);
                log.info("创建新会话，userId: {}, sessionId: {}", userId, sessionId);
            } else {
                try {
                    sessionId = Long.parseLong(sessionIdStr);
                } catch (NumberFormatException e) {
                    log.warn("sessionId格式错误，userId: {}", userId);
                    return ResponseEntity.badRequest().body(Map.of(
                            "success", false,
                            "error", "sessionId格式错误",
                            "timestamp", System.currentTimeMillis()
                    ));
                }
            }

            // 使用默认系统提示（如果未提供）
            if (systemPrompt == null || systemPrompt.trim().isEmpty()) {
                systemPrompt = DEFAULT_CHAT_SYSTEM_PROMPT;
            }

            log.info("收到AI聊天请求，userId: {}, sessionId: {}, 系统提示: {}, 消息长度: {}",
                    userId, sessionId, systemPrompt, message.length());

            // 调用AI服务
            String response = deepSeekService.chat(userId, sessionId, systemPrompt, message);

            // 检查是否为DeepSeek API错误
            if (response != null && response.startsWith("ERROR:DEEPSEEK_401")) {
                log.error("DeepSeek API Key无效或过期，userId: {}", userId);
                return ResponseEntity.ok(Map.of(
                        "success", false,
                        "error", "AI服务API Key无效或已过期，请联系管理员更新配置",
                        "errorCode", "DEEPSEEK_401",
                        "timestamp", System.currentTimeMillis()
                ));
            }
            if (response != null && response.startsWith("ERROR:API_HTTP_")) {
                log.error("DeepSeek API HTTP错误，userId: {}, response: {}", userId, response);
                return ResponseEntity.ok(Map.of(
                        "success", false,
                        "error", "AI服务暂时不可用，请稍后重试",
                        "errorCode", response,
                        "timestamp", System.currentTimeMillis()
                ));
            }
            if (response != null && response.startsWith("ERROR:API_EXCEPTION:")) {
                log.error("DeepSeek API异常，userId: {}, response: {}", userId, response);
                return ResponseEntity.ok(Map.of(
                        "success", false,
                        "error", "AI服务请求异常，请稍后重试",
                        "errorCode", "API_EXCEPTION",
                        "timestamp", System.currentTimeMillis()
                ));
            }

            // 返回成功结果
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "response", response,
                    "sessionId", sessionId,
                    "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("处理AI聊天请求失败", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", "服务器内部错误: " + (e.getMessage() != null ? e.getMessage() : "未知错误"),
                    "timestamp", System.currentTimeMillis()
            ));
        }
    }

    /**
     * 检查AI服务状态
     * @return 服务状态
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> checkStatus() {
        try {
            boolean isAvailable = deepSeekService.checkApiStatus();
            return ResponseEntity.ok(Map.of(
                    "service", "DeepSeek AI",
                    "status", isAvailable ? "available" : "unavailable",
                    "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("检查服务状态失败", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "service", "DeepSeek AI",
                    "status", "error",
                    "error", e.getMessage(),
                    "timestamp", System.currentTimeMillis()
            ));
        }
    }

    /**
     * 查询用户的会话列表
     * @param userId 用户ID
     * @return 会话列表
     */
    @GetMapping("/sessions/{userId}")
    public ResponseEntity<Map<String, Object>> getSessions(@PathVariable String userId) {
        try {
            log.info("查询用户会话列表，userId: {}", userId);
            List<ChatSession> sessions = chatRecordService.getSessionsByUserId(userId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", sessions,
                    "count", sessions.size(),
                    "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("查询会话列表失败，userId: {}", userId, e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", "查询会话失败：" + e.getMessage(),
                    "timestamp", System.currentTimeMillis()
            ));
        }
    }

    /**
     * 查询会话内的消息记录
     * @param sessionId 会话ID
     * @return 消息列表
     */
    @GetMapping("/records/{sessionId}")
    public ResponseEntity<Map<String, Object>> getRecords(@PathVariable Long sessionId) {
        try {
            log.info("查询会话消息记录，sessionId: {}", sessionId);
            List<ChatRecord> records = chatRecordService.getRecordsBySessionId(sessionId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "data", records,
                    "count", records.size(),
                    "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("查询消息记录失败，sessionId: {}", sessionId, e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", "查询消息失败：" + e.getMessage(),
                    "timestamp", System.currentTimeMillis()
            ));
        }
    }

    /**
     * 创建新会话
     * @param request 请求参数（userId, title）
     * @return 新会话ID
     */
    @PostMapping("/create-session")
    public ResponseEntity<Map<String, Object>> createSession(@RequestBody Map<String, Object> request) {
        try {
            String userId = strVal(request, "userId");
            String title = strVal(request, "title");

            if (userId == null || userId.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "用户ID不能为空",
                        "timestamp", System.currentTimeMillis()
                ));
            }

            Long sessionId = chatRecordService.createSession(userId, title);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "sessionId", sessionId,
                    "message", "会话创建成功",
                    "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("创建会话失败", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", "创建会话失败：" + e.getMessage(),
                    "timestamp", System.currentTimeMillis()
            ));
        }
    }

    /**
     * 删除会话（级联删除消息）
     * @param sessionId 会话ID
     * @param userId 用户ID
     * @return 删除结果
     */
    @DeleteMapping("/session/{sessionId}/{userId}")
    public ResponseEntity<Map<String, Object>> deleteSession(
            @PathVariable Long sessionId,
            @PathVariable String userId) {
        try {
            log.info("删除会话，sessionId: {}, userId: {}", sessionId, userId);
            chatRecordService.deleteSession(sessionId, userId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "会话删除成功",
                    "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("删除会话失败，sessionId: {}, userId: {}", sessionId, userId, e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", "删除会话失败：" + e.getMessage(),
                    "timestamp", System.currentTimeMillis()
            ));
        }
    }

    /**
     * 清空会话内的消息
     * @param sessionId 会话ID
     * @param userId 用户ID
     * @return 清空结果
     */
    @DeleteMapping("/records/{sessionId}/{userId}")
    public ResponseEntity<Map<String, Object>> clearRecords(
            @PathVariable Long sessionId,
            @PathVariable String userId) {
        try {
            log.info("清空会话消息，sessionId: {}, userId: {}", sessionId, userId);
            chatRecordService.clearSessionRecords(sessionId, userId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "消息清空成功",
                    "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("清空消息失败，sessionId: {}, userId: {}", sessionId, userId, e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", "清空消息失败：" + e.getMessage(),
                    "timestamp", System.currentTimeMillis()
            ));
        }
    }

    /**
     * 智能行程生成接口
     * 根据目的地、天数、用户意图，让 AI 生成结构化行程
     * @param request 请求参数（userId, sessionId, destination, days, theme, budget）
     * @return 行程内容
     */
    @PostMapping("/generate-itinerary")
    public ResponseEntity<Map<String, Object>> generateItinerary(@RequestBody Map<String, Object> request) {
        try {
            String userId = strVal(request, "userId");
            if (userId == null) userId = "";
            String sessionIdStr = strVal(request, "sessionId");
            String destination = strVal(request, "destination"); if (destination == null) destination = "中国";
            String days = strVal(request, "days"); if (days == null) days = "3";
            String theme  = strVal(request, "theme");  if (theme == null) theme = "";
            String budget = strVal(request, "budget"); if (budget == null) budget = "";
            String extra  = strVal(request, "extra");  if (extra == null) extra = "";

            if (userId.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", "缺少userId"));
            }

            // 构建行程生成提示词
            StringBuilder promptBuilder = new StringBuilder();
            promptBuilder.append("你是一个专业旅游规划师。请为以下旅行需求生成一份详细的旅行行程：\n");
            promptBuilder.append("目的地：").append(destination).append("\n");
            promptBuilder.append("旅行天数：").append(days).append("天\n");
            if (!theme.isEmpty()) promptBuilder.append("旅行主题：").append(theme).append("\n");
            if (!budget.isEmpty()) promptBuilder.append("预算：").append(budget).append("\n");
            if (!extra.isEmpty()) promptBuilder.append("其他要求：").append(extra).append("\n");
            promptBuilder.append("\n请按照如下格式输出每日安排（使用自然语言，包含时间、景点/餐厅/酒店名称、地址、推荐理由、预计时长和费用）：\n");
            promptBuilder.append("第1天：...\n第2天：...\n以此类推。最后附上总预算估算和温馨提示。");

            Long sessionId;
            try {
                sessionId = (sessionIdStr != null && !sessionIdStr.isEmpty()) ? Long.parseLong(sessionIdStr) : chatRecordService.createSession(userId, destination + " " + days + "天行程");
            } catch (NumberFormatException e) {
                sessionId = chatRecordService.createSession(userId, destination + " " + days + "天行程");
            }

            String systemPrompt = "你是一位专业旅行规划师。请用自然、像真人交流的中文来写行程，别太像模板。"
                    + "内容要靠谱、具体，尽量落到真实景点、地址、交通顺序、时间安排和费用参考上。";
            String response = deepSeekService.chat(userId, sessionId, systemPrompt, promptBuilder.toString());

            log.info("行程生成成功，userId: {}, destination: {}, days: {}", userId, destination, days);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "response", response,
                    "sessionId", sessionId,
                    "destination", destination,
                    "days", days,
                    "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("行程生成失败", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", "行程生成失败：" + (e.getMessage() != null ? e.getMessage() : "未知错误"),
                    "timestamp", System.currentTimeMillis()
            ));
        }
    }

    /**
     * 语音转文字接口
     * 接收音频文件，返回识别结果
     * @param audio 音频文件（MultipartFile）
     * @return 识别文字
     */
    @PostMapping("/voice2text")
    public ResponseEntity<Map<String, Object>> voice2text(@RequestParam("audio") MultipartFile audio) {
        try {
            if (audio == null || audio.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "success", false,
                        "error", "音频文件不能为空"
                ));
            }

            log.info("收到语音识别请求，文件大小: {} bytes, 类型: {}", audio.getSize(), audio.getContentType());

            // TODO: 接入讯飞语音识别 SDK（XfAPIUtils）
            // 此处为降级方案：提示用户当前语音识别需要讯飞SDK配置
            // 如已配置讯飞，可替换为：String text = xfAPIUtils.speech2text(audio.getBytes());
            String placeholderText = "您好，请问有什么旅行问题需要帮助？";

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "text", placeholderText,
                    "message", "语音识别成功（演示模式）",
                    "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("语音识别失败", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", "语音识别失败：" + (e.getMessage() != null ? e.getMessage() : "未知错误"),
                    "timestamp", System.currentTimeMillis()
            ));
        }
    }

    /**
     * RAG 增强聊天接口
     * 检索平台游记将真实用户经验拼入 systemPrompt，提升 AI 回复可信度
     */
    @PostMapping("/rag-chat")
    public ResponseEntity<Map<String, Object>> ragChat(@RequestBody Map<String, Object> request) {
        try {
            String userId = strVal(request, "userId");
            String sessionIdStr = strVal(request, "sessionId");
            String message = strVal(request, "message");
            String keyword = strVal(request, "keyword"); if (keyword == null) keyword = "";
            String baseSystemPrompt = strVal(request, "systemPrompt");
            if (baseSystemPrompt == null) baseSystemPrompt =
                    "你是一位专业但不生硬的中文旅行助手。请自然一点回答，像真人正常聊天，"
                            + "内容保持准确、简洁、实用。";

            if (userId == null || userId.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", "缺少userId"));
            }
            if (message == null || message.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("success", false, "error", "消息内容不能为空"));
            }

            // 处理会话ID
            Long sessionId;
            if (sessionIdStr == null || sessionIdStr.trim().isEmpty()) {
                String title = message.length() > 20 ? message.substring(0, 20) + "..." : message;
                sessionId = chatRecordService.createSession(userId, title);
            } else {
                try {
                    sessionId = Long.parseLong(sessionIdStr);
                } catch (NumberFormatException e) {
                    return ResponseEntity.badRequest().body(Map.of("success", false, "error", "sessionId格式错误"));
                }
            }

            // 将 keyword 按空格分割为关键词列表
            List<String> keywords = Arrays.stream(keyword.split("\\s+"))
                    .filter(k -> k.length() >= 2)
                    .collect(Collectors.toList());
            // keyword 为空时尝试从 message 提取地名/主题词
            if (keywords.isEmpty()) {
                keywords = extractKeywordsFromMessage(message);
            }

            // RAG 检索游记
            List<Map<String, Object>> sources = List.of();
            String ragContext = "";
            if (!keywords.isEmpty()) {
                sources = blogService.searchForRag(keywords, 3, 5);
                if (!sources.isEmpty()) {
                    StringBuilder sb = new StringBuilder();
                    sb.append("以下是本平台真实用户的旅行经验（仅供参考）：\n");
                    for (Map<String, Object> src : sources) {
                        sb.append("【").append(src.get("title")).append("》-")
                          .append(src.get("authorName")).append("\n")
                          .append(src.get("excerpt")).append("\n\n");
                    }
                    ragContext = sb.toString();
                }
            }

            // 拼接增强的 systemPrompt
            String systemPrompt = baseSystemPrompt;
            if (!ragContext.isEmpty()) {
                systemPrompt += "\n\n" + ragContext
                        + "请为用户回答时尽量结合上述经验，可引用具体细节提升回复可信度。";
            }

            log.info("RAG聊天，userId: {}, sessionId: {}, keywords: {}, 游记数: {}",
                    userId, sessionId, keywords, sources.size());

            String response = deepSeekService.chat(userId, sessionId, systemPrompt, message);

            // 检查DeepSeek API错误
            if (response != null && response.startsWith("ERROR:DEEPSEEK_401")) {
                return ResponseEntity.ok(Map.of("success", false, "error", "AI服务API Key无效或已过期，请联系管理员更新配置", "errorCode", "DEEPSEEK_401", "timestamp", System.currentTimeMillis()));
            }
            if (response != null && response.startsWith("ERROR:")) {
                return ResponseEntity.ok(Map.of("success", false, "error", "AI服务暂时不可用，请稍后重试", "errorCode", response, "timestamp", System.currentTimeMillis()));
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "response", response,
                    "sessionId", sessionId,
                    "sources", sources,
                    "timestamp", System.currentTimeMillis()
            ));
        } catch (Exception e) {
            log.error("RAG聊天失败", e);
            return ResponseEntity.internalServerError().body(Map.of(
                    "success", false,
                    "error", "RAG服务异常：" + (e.getMessage() != null ? e.getMessage() : "未知错误"),
                    "timestamp", System.currentTimeMillis()
            ));
        }
    }

    /**
     * 从用户消息中提取关键词（备用，当前端未传 keyword 时调用）
     */
    private static String strVal(Map<String, Object> map, String key) {
        Object v = map.get(key);
        return v == null ? null : v.toString();
    }

    private List<String> extractKeywordsFromMessage(String message) {
        String[] stopWords = {"我","想","去","的","了","在","有","什么","哪些","怎么","一下","那些","比较"};
        return Arrays.stream(message.replaceAll("[\uff0c。？！,?!\\s]+", " ").split(" "))
                .filter(w -> w.length() >= 2 && Arrays.stream(stopWords).noneMatch(w::equals))
                .distinct()
                .limit(4)
                .collect(Collectors.toList());
    }
}
