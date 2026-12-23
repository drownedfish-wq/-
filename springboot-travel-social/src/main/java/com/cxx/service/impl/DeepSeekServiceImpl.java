package com.cxx.service.impl;

import com.cxx.dto.ChatRequest;
import com.cxx.dto.ChatResponse;
import com.cxx.service.ChatRecordService;
import com.cxx.service.DeepSeekService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * DeepSeek AI 服务实现类
 */
@Slf4j
@Service
public class DeepSeekServiceImpl implements DeepSeekService {

    private static final String DEFAULT_CHAT_SYSTEM_PROMPT =
            "你是一位懂旅行、也很会沟通的中文助手。回答请像真人正常聊天，不要模板腔，不要每句话都特别工整。"
                    + "可以带一点自然的口语衔接，但别太多。内容要准确、具体、可信，优先给出能直接落地的建议。";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final ExecutorService executorService;
    private final ChatRecordService chatRecordService;

    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.base-url}")
    private String baseUrl;

    @Value("${deepseek.api.model:deepseek-chat}")
    private String model;

    @Value("${deepseek.api.temperature:0.7}")
    private Double temperature;

    @Value("${deepseek.api.max-tokens:2048}")
    private Integer maxTokens;

    @Autowired
    public DeepSeekServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper, ChatRecordService chatRecordService) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.executorService = Executors.newFixedThreadPool(10);
        this.chatRecordService = chatRecordService;
    }

    /**
     * 基础聊天方法（带用户ID和会话ID，自动保存记录）
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @param userMessage 用户消息
     * @return AI回复
     */
    @Override
    public String chat(String userId, Long sessionId, String userMessage) {
        // 参数校验
        if (userMessage == null || userMessage.trim().isEmpty()) {
            String errorMsg = "请提供要咨询的问题内容。";
            // 保存错误提示作为AI回复
            chatRecordService.saveRecord(sessionId, userId, errorMsg, "ai");
            return errorMsg;
        }

        // 保存用户消息
        chatRecordService.saveRecord(sessionId, userId, userMessage, "user");

        // 调用AI接口
        String aiResponse = chat(DEFAULT_CHAT_SYSTEM_PROMPT, userMessage);

        // 只有非错误回复才保存
        if (aiResponse != null && !aiResponse.startsWith("ERROR:")) {
            chatRecordService.saveRecord(sessionId, userId, aiResponse, "ai");
        }

        return aiResponse;
    }

    /**
     * 基础聊天方法（带系统提示、用户ID和会话ID，自动保存记录）
     * @param userId 用户ID
     * @param sessionId 会话ID
     * @param systemPrompt 系统提示
     * @param userMessage 用户消息
     * @return AI回复
     */
    @Override
    public String chat(String userId, Long sessionId, String systemPrompt, String userMessage) {
        // 参数校验
        if (userMessage == null || userMessage.trim().isEmpty()) {
            String errorMsg = "请提供要咨询的问题内容。";
            chatRecordService.saveRecord(sessionId, userId, errorMsg, "ai");
            return errorMsg;
        }

        // 保存用户消息
        chatRecordService.saveRecord(sessionId, userId, userMessage, "user");

        // 调用AI接口
        String aiResponse = chat(systemPrompt, userMessage);

        // 只有非错误回复才保存
        if (aiResponse != null && !aiResponse.startsWith("ERROR:")) {
            chatRecordService.saveRecord(sessionId, userId, aiResponse, "ai");
        }

        return aiResponse;
    }

    /**
     * 基础聊天方法（无用户ID，仅调用AI接口）
     * @param userMessage 用户消息
     * @return AI回复
     */
    @Override
    public String chat(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return "请提供要咨询的问题内容。";
        }
        return chat(DEFAULT_CHAT_SYSTEM_PROMPT, userMessage);
    }

    /**
     * 基础聊天方法（带系统提示，无用户ID）
     * @param systemPrompt 系统提示
     * @param userMessage 用户消息
     * @return AI回复
     */
    @Override
    public String chat(String systemPrompt, String userMessage) {
        // 参数校验
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return "请提供要咨询的问题内容。";
        }

        String url = baseUrl + "/chat/completions";

        try {
            log.info("Sending request to DeepSeek API, user message length: {}", userMessage.length());

            // 创建请求头
            HttpHeaders headers = createHeaders();

            // 创建消息
            ChatRequest.Message systemMessage = new ChatRequest.Message("system", systemPrompt);
            ChatRequest.Message userMessageObj = new ChatRequest.Message("user", userMessage);

            // 创建请求体
            ChatRequest request = new ChatRequest();
            request.setModel(model);
            request.setMessages(Arrays.asList(systemMessage, userMessageObj));
            request.setTemperature(temperature);
            request.setMaxTokens(maxTokens);

            // 创建HTTP实体
            HttpEntity<ChatRequest> entity = new HttpEntity<>(request, headers);

            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            log.debug("Response status: {}", response.getStatusCode());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                ChatResponse chatResponse = objectMapper.readValue(response.getBody(), ChatResponse.class);
                if (chatResponse.getChoices() != null && !chatResponse.getChoices().isEmpty()) {
                    return chatResponse.getChoices().get(0).getMessage().getContent();
                }
            } else {
                log.error("API请求失败，状态码：{}", response.getStatusCode());
                return "ERROR:API_HTTP_" + response.getStatusCode().value();
            }

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            log.error("调用DeepSeek API HTTP错误，状态码：{}，响应：{}", e.getStatusCode(), e.getResponseBodyAsString());
            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                return "ERROR:DEEPSEEK_401";
            }
            return "ERROR:API_HTTP_" + e.getStatusCode().value();
        } catch (Exception e) {
            log.error("调用DeepSeek API异常", e);
            return "ERROR:API_EXCEPTION:" + e.getMessage();
        }

        return "未收到有效响应";
    }

    /**
     * 异步聊天方法
     * @param userMessage 用户消息
     * @return 异步结果
     */
    @Override
    public CompletableFuture<String> chatAsync(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return CompletableFuture.completedFuture("请提供要咨询的问题内容。");
        }
        return CompletableFuture.supplyAsync(() -> chat(userMessage), executorService);
    }

    /**
     * 带参数的聊天方法
     * @param request 聊天请求
     * @return AI回复
     */
    @Override
    public String chatWithParams(ChatRequest request) {
        if (request.getMessages() != null && !request.getMessages().isEmpty()) {
            ChatRequest.Message lastMessage = request.getMessages().get(request.getMessages().size() - 1);
            if (lastMessage.getContent() instanceof String) {
                String content = (String) lastMessage.getContent();
                if (content != null && !content.trim().isEmpty()) {
                    return chat(content);
                }
            }
        }
        return "消息格式不正确或内容为空";
    }

    /**
     * 检查API状态
     * @return 是否可用
     */
    @Override
    public boolean checkApiStatus() {
        try {
            // 发送一个简单的测试请求
            String testResponse = chat("Hello");
            return testResponse != null && !testResponse.contains("请求失败")
                    && !testResponse.contains("出错");
        } catch (Exception e) {
            log.error("检查API状态失败", e);
            return false;
        }
    }

    /**
     * 带 function calling 的聊天 —— Agent 核心
     * 与 chat() 的区别：直接返回 ChatResponse 对象（含 tool_calls），不抽取 content 字符串
     * temperature 降到 0.3，工具选择决策更稳定
     */
    @Override
    public ChatResponse chatWithTools(List<ChatRequest.Message> messages, List<ChatRequest.Tool> tools) {
        String url = baseUrl + "/chat/completions";
        try {
            HttpHeaders headers = createHeaders();

            ChatRequest request = new ChatRequest();
            request.setModel(model);
            request.setMessages(messages);
            request.setTemperature(0.3);          // 工具调用时降低随机性，决策更稳定
            request.setMaxTokens(maxTokens);
            if (tools != null && !tools.isEmpty()) {
                request.setTools(tools);
                request.setToolChoice("auto");    // 让模型自主决定
            }

            // 打印请求体，便于排查 400 等问题
            try {
                log.info("[chatWithTools] 请求体: {}", objectMapper.writeValueAsString(request));
            } catch (Exception ignore) {}

            HttpEntity<ChatRequest> entity = new HttpEntity<>(request, headers);
            ResponseEntity<String> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return objectMapper.readValue(response.getBody(), ChatResponse.class);
            }
            log.error("chatWithTools API失败，状态码：{}，响应体：{}", response.getStatusCode(), response.getBody());
            return null;

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            // 400/401 等：打印 DeepSeek 返回的原始错误体，这是排查 400 的关键
            log.error("chatWithTools HTTP错误：{}，响应体：{}", e.getStatusCode(), e.getResponseBodyAsString());
            return null;
        } catch (Exception e) {
            log.error("chatWithTools 异常", e);
            return null;
        }
    }

    /**
     * 创建请求头
     * @return HTTP请求头
     */
    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", "Bearer " + apiKey);
        headers.set("Accept", "application/json");
        return headers;
    }

    /**
     * 简化版本聊天（内部使用）
     */
    private String simpleChatInternal(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return "请提供要咨询的问题内容。";
        }

        String url = baseUrl + "/chat/completions";

        try {
            log.info("Sending simple chat request, user message length: {}", userMessage.length());

            // 构建JSON请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);

            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", DEFAULT_CHAT_SYSTEM_PROMPT);
            messages.add(systemMsg);

            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);

            requestBody.put("messages", messages);
            requestBody.put("temperature", temperature);
            requestBody.put("max_tokens", maxTokens);

            String jsonBody = objectMapper.writeValueAsString(requestBody);
            log.debug("Simple request body: {}", jsonBody);

            // 创建请求头
            HttpHeaders headers = createHeaders();
            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> responseMap = objectMapper.readValue(response.getBody(), Map.class);
                List<Map<String, Object>> choices = (List<Map<String, Object>>) responseMap.get("choices");
                if (choices != null && !choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, String> message = (Map<String, String>) choice.get("message");
                    return message != null ? message.get("content") : "未收到有效回复";
                }
            }

        } catch (org.springframework.web.client.HttpClientErrorException e) {
            log.error("调用DeepSeek API HTTP错误，状态码：{}，响应：{}", e.getStatusCode(), e.getResponseBodyAsString());
            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                return "ERROR:DEEPSEEK_401";
            }
            return "ERROR:API_HTTP_" + e.getStatusCode().value();
        } catch (Exception e) {
            log.error("调用DeepSeek API异常", e);
            return "ERROR:API_EXCEPTION:" + e.getMessage();
        }

        return "未收到有效响应";
    }

    /**
     * 清理资源
     */
    public void destroy() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
            log.info("DeepSeekService线程池已关闭");
        }
    }
}
