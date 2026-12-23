package com.cxx.utils;

import com.cxx.config.ZhipuConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * 智谱 AI (Zhipu AI) 工具类
 * 支持多模态对话（文本 + 图片）
 * @Author cxx
 * @Date 2026/3/14
 */
@Component
@Slf4j
public class ZhipuUtils {

    @Autowired
    private ZhipuConfig zhipuConfig;

    @Autowired
    private RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 发送纯文本消息
     * @param text 文本内容
     * @return AI 响应
     */
    public String sendTextMessage(String text) {
        try {
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", zhipuConfig.getModel());

            ArrayNode messages = objectMapper.createArrayNode();
            ObjectNode message = objectMapper.createObjectNode();
            message.put("role", "user");

            ArrayNode content = objectMapper.createArrayNode();
            ObjectNode textContent = objectMapper.createObjectNode();
            textContent.put("type", "text");
            textContent.put("text", text);
            content.add(textContent);

            message.set("content", content);
            messages.add(message);
            requestBody.set("messages", messages);

            ObjectNode thinking = objectMapper.createObjectNode();
            thinking.put("type", "enabled");
            requestBody.set("thinking", thinking);

            return sendRequest(requestBody);
        } catch (Exception e) {
            log.error("发送文本消息失败", e);
            return "发送消息失败: " + e.getMessage();
        }
    }

    /**
     * 发送图文混合消息（多模态）
     * @param text 文本内容
     * @param imageUrl 图片URL
     * @return AI 响应
     */
    public String sendVisionMessage(String text, String imageUrl) {
        try {
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", zhipuConfig.getModel());

            ArrayNode messages = objectMapper.createArrayNode();
            ObjectNode message = objectMapper.createObjectNode();
            message.put("role", "user");

            ArrayNode content = objectMapper.createArrayNode();

            // 图片内容
            ObjectNode imageContent = objectMapper.createObjectNode();
            imageContent.put("type", "image_url");
            ObjectNode imageUrlNode = objectMapper.createObjectNode();
            imageUrlNode.put("url", imageUrl);
            imageContent.set("image_url", imageUrlNode);
            content.add(imageContent);

            // 文本内容
            ObjectNode textContent = objectMapper.createObjectNode();
            textContent.put("type", "text");
            textContent.put("text", text);
            content.add(textContent);

            message.set("content", content);
            messages.add(message);
            requestBody.set("messages", messages);

            ObjectNode thinking = objectMapper.createObjectNode();
            thinking.put("type", "enabled");
            requestBody.set("thinking", thinking);

            return sendRequest(requestBody);
        } catch (Exception e) {
            log.error("发送图文消息失败", e);
            return "发送消息失败: " + e.getMessage();
        }
    }

    /**
     * 发送多张图片和文本消息
     * @param text 文本内容
     * @param imageUrls 图片URL列表
     * @return AI 响应
     */
    public String sendMultiVisionMessage(String text, List<String> imageUrls) {
        try {
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", zhipuConfig.getModel());

            ArrayNode messages = objectMapper.createArrayNode();
            ObjectNode message = objectMapper.createObjectNode();
            message.put("role", "user");

            ArrayNode content = objectMapper.createArrayNode();

            // 添加所有图片
            for (String imageUrl : imageUrls) {
                ObjectNode imageContent = objectMapper.createObjectNode();
                imageContent.put("type", "image_url");
                ObjectNode imageUrlNode = objectMapper.createObjectNode();
                imageUrlNode.put("url", imageUrl);
                imageContent.set("image_url", imageUrlNode);
                content.add(imageContent);
            }

            // 文本内容
            ObjectNode textContent = objectMapper.createObjectNode();
            textContent.put("type", "text");
            textContent.put("text", text);
            content.add(textContent);

            message.set("content", content);
            messages.add(message);
            requestBody.set("messages", messages);

            ObjectNode thinking = objectMapper.createObjectNode();
            thinking.put("type", "enabled");
            requestBody.set("thinking", thinking);

            return sendRequest(requestBody);
        } catch (Exception e) {
            log.error("发送多图文消息失败", e);
            return "发送消息失败: " + e.getMessage();
        }
    }

    /**
     * 发送请求到智谱 AI API
     * @param requestBody 请求体
     * @return AI 响应内容
     */
    private String sendRequest(ObjectNode requestBody) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + zhipuConfig.getKey());

            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    zhipuConfig.getBaseUrl() + "/chat/completions",
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                JsonNode jsonResponse = objectMapper.readTree(response.getBody());
                JsonNode choices = jsonResponse.get("choices");
                if (choices != null && choices.isArray() && choices.size() > 0) {
                    JsonNode firstChoice = choices.get(0);
                    JsonNode message = firstChoice.get("message");
                    if (message != null) {
                        return message.get("content").asText();
                    }
                }
                return response.getBody();
            } else {
                log.error("智谱 AI 请求失败: {}", response.getStatusCode());
                return "请求失败: " + response.getStatusCode();
            }
        } catch (Exception e) {
            log.error("发送请求失败", e);
            return "发送请求失败: " + e.getMessage();
        }
    }
}
