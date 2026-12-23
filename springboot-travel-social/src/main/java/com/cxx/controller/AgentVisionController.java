package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.utils.ZhipuUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Agent 视觉能力控制器
 * 入口：/api/agent/vision/*
 *
 * 复用智谱 glm-4.6v（多模态模型）实现图片理解：
 *   - product      商品图分析（识别商品、卖点、适用场景）
 *   - blog-material 游记素材分析（识别地点、氛围、拍照建议）
 *   - scenic       景点图分析（识别景点、介绍、游玩提示）
 *   - ocr          文字识别（提取图片中的文字）
 */
@Slf4j
@RestController
@RequestMapping("/api/agent/vision")
@RequiredArgsConstructor
public class AgentVisionController {

    private final ZhipuUtils zhipuUtils;

    /** 商品图分析：POST /api/agent/vision/product */
    @PostMapping("/product")
    public R analyzeProduct(@RequestBody Map<String, Object> req) {
        return analyze(req, "商品", "你是一个电商商品分析助手。请识别图片中的商品，"
                + "描述它的品类、外观特征、可能的使用场景和卖点。用简洁的中文回答。");
    }

    /** 游记素材分析：POST /api/agent/vision/blog-material */
    @PostMapping("/blog-material")
    public R analyzeBlogMaterial(@RequestBody Map<String, Object> req) {
        return analyze(req, "游记素材", "你是一个旅行博主助手。请分析图片中的旅行场景，"
                + "描述地点氛围、天气光线、适合的拍照风格，并给出配文建议。用自然的中文回答。");
    }

    /** 景点图分析：POST /api/agent/vision/scenic */
    @PostMapping("/scenic")
    public R analyzeScenic(@RequestBody Map<String, Object> req) {
        return analyze(req, "景点", "你是一个旅行导游助手。请识别图片中的景点或地标，"
                + "介绍它的特色、游玩建议和注意事项。若无法确定，请描述画面内容并给出旅行建议。用中文回答。");
    }

    /** OCR 文字识别：POST /api/agent/vision/ocr */
    @PostMapping("/ocr")
    public R ocr(@RequestBody Map<String, Object> req) {
        return analyze(req, "OCR", "请识别并提取图片中的所有文字，保持原有段落结构，"
                + "按顺序原样输出。若图片没有文字，请说明。");
    }

    /**
     * 统一视觉分析入口
     */
    private R analyze(Map<String, Object> req, String type, String defaultPrompt) {
        try {
            String imageUrl = strVal(req, "imageUrl");
            if (imageUrl == null || imageUrl.trim().isEmpty()) {
                return R.error("缺少 imageUrl");
            }
            // 优先用前端传入的 prompt，否则用各场景默认 prompt
            String prompt = strVal(req, "prompt");
            if (prompt == null || prompt.trim().isEmpty()) {
                prompt = defaultPrompt;
            }

            log.info("[Vision] {} 分析 imageUrl={}", type, imageUrl);
            String result = zhipuUtils.sendVisionMessage(prompt, imageUrl);

            Map<String, Object> data = new HashMap<>();
            data.put("type", type);
            data.put("result", result);
            data.put("imageUrl", imageUrl);
            return R.success(data);
        } catch (Exception e) {
            log.error("[Vision] {} 分析失败", type, e);
            return R.error(type + "分析失败：" + e.getMessage());
        }
    }

    private String strVal(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : v.toString();
    }
}
