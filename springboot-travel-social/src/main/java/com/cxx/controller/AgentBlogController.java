package com.cxx.controller;

import com.cxx.entity.Blog;
import com.cxx.entity.R;
import com.cxx.service.BlogService;
import com.cxx.service.DeepSeekService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Agent 游记生成控制器
 * 入口：/api/agent/blog/*
 *
 *   - generate  AI 生成游记（DeepSeek 生成内容 → 保存为 Blog，source 通过 type 标识）
 *
 * 用于「AI 帮用户写游记」场景，生成内容后存库，后续可被 RAG 检索复用。
 */
@Slf4j
@RestController
@RequestMapping("/api/agent/blog")
@RequiredArgsConstructor
public class AgentBlogController {

    private final DeepSeekService deepSeekService;
    private final BlogService blogService;

    /** AI 生成游记：POST /api/agent/blog/generate {userId, message, context?} */
    @PostMapping("/generate")
    public R generate(@RequestBody Map<String, Object> req) {
        try {
            String message = strVal(req, "message");
            Long userId = parseLong(strVal(req, "userId"));
            if (message == null || message.trim().isEmpty()) {
                return R.error("消息不能为空");
            }

            String systemPrompt = "你是「步履不停」小程序的旅行游记助手。"
                    + "请根据用户的旅行经历描述，生成一篇结构清晰、文字自然的游记。"
                    + "包含：标题、地点、亮点、行程片段、心得体会。用第一人称中文，不要模板腔。";

            String content = deepSeekService.chat(systemPrompt, message);

            // 提取标题（取第一行或前20字）
            String title = message.length() > 20 ? message.substring(0, 20) + "..." : message;

            // 保存为游记（source 用 type 字段标识为 AI 生成）
            Blog blog = new Blog();
            blog.setUserId(userId != null ? userId : 1L);
            blog.setTitle(title);
            blog.setContent(content);
            blog.setType("攻略");
            blog.setStatus(true);
            blog.setLiked(0);
            blog.setDeleted(0);
            boolean saved = blogService.save(blog);

            Map<String, Object> data = new HashMap<>();
            data.put("blogId", blog.getId());
            data.put("title", title);
            data.put("content", content);
            data.put("saved", saved);
            return R.success(data);
        } catch (Exception e) {
            log.error("AI 生成游记失败", e);
            return R.error("生成游记失败：" + e.getMessage());
        }
    }

    private String strVal(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : v.toString();
    }

    private Long parseLong(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return null; }
    }
}
