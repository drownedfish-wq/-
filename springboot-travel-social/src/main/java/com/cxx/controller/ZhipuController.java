package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.utils.ZhipuUtils;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 智谱 AI (Zhipu AI) 控制器
 * 提供多模态对话接口（文本 + 图片）
 * @Author cxx
 * @Date 2026/3/14
 */
@RestController
@RequestMapping("/zhipu")
public class ZhipuController {

    @Autowired
    private ZhipuUtils zhipuUtils;

    /**
     * 纯文本对话
     * @param request 包含文本内容
     * @return AI 响应
     */
    @PostMapping("/chat")
    public R chat(@RequestBody TextRequest request) {
        try {
            String response = zhipuUtils.sendTextMessage(request.getText());
            return R.success(response);
        } catch (Exception e) {
            return R.error("对话失败: " + e.getMessage());
        }
    }

    /**
     * 图文对话（单张图片）
     * @param request 包含文本和图片URL
     * @return AI 响应
     */
    @PostMapping("/vision")
    public R visionChat(@RequestBody VisionRequest request) {
        try {
            String response = zhipuUtils.sendVisionMessage(request.getText(), request.getImageUrl());
            return R.success(response);
        } catch (Exception e) {
            return R.error("图文对话失败: " + e.getMessage());
        }
    }

    /**
     * 图文对话（多张图片）
     * @param request 包含文本和多个图片URL
     * @return AI 响应
     */
    @PostMapping("/multi-vision")
    public R multiVisionChat(@RequestBody MultiVisionRequest request) {
        try {
            String response = zhipuUtils.sendMultiVisionMessage(request.getText(), request.getImageUrls());
            return R.success(response);
        } catch (Exception e) {
            return R.error("多图文对话失败: " + e.getMessage());
        }
    }

    /**
     * 测试接口 - 简单 GET 请求
     * @param text 文本内容
     * @return AI 响应
     */
    @GetMapping("/test/{text}")
    public String testChat(@PathVariable String text) {
        return zhipuUtils.sendTextMessage(text);
    }

    // ==================== 请求DTO ====================

    @Data
    public static class TextRequest {
        private String text;
    }

    @Data
    public static class VisionRequest {
        private String text;
        private String imageUrl;
    }

    @Data
    public static class MultiVisionRequest {
        private String text;
        private List<String> imageUrls;
    }
}
