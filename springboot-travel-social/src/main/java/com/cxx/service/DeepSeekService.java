package com.cxx.service;

import com.cxx.dto.ChatRequest;
import com.cxx.dto.ChatResponse;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface DeepSeekService {

    /**
     * 同步聊天方法
     * @param userMessage 用户消息
     * @return AI回复
     */
    String chat(String userMessage);

    /**
     * 带系统提示的聊天方法
     * @param systemPrompt 系统提示词
     * @param userMessage 用户消息
     * @return AI回复
     */
    String chat(String systemPrompt, String userMessage);

    String chat(String userId, Long sessionId, String userMessage);
    String chat(String userId, Long sessionId, String systemPrompt, String userMessage);

    /**
     * 异步聊天方法
     * @param userMessage 用户消息
     * @return CompletableFuture AI回复
     */
    CompletableFuture<String> chatAsync(String userMessage);

    /**
     * 带参数的聊天方法
     * @param request 聊天请求
     * @return AI回复
     */
    String chatWithParams(ChatRequest request);

    /**
     * 检查API状态
     * @return 是否可用
     */
    boolean checkApiStatus();

    /**
     * 带 function calling 的聊天（Agent 核心方法）
     * 与 chat() 的区别：直接返回 ChatResponse 对象（含可能的 tool_calls），不抽取 content 字符串
     *
     * @param messages 完整消息列表（含 system / user / assistant / tool）
     * @param tools    工具列表，null 表示不启用工具
     * @return DeepSeek 原始响应（含可能的 tool_calls），失败返回 null
     */
    ChatResponse chatWithTools(List<ChatRequest.Message> messages, List<ChatRequest.Tool> tools);
}