package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.service.BlogService;
import com.cxx.service.DeepSeekService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * Agent RAG 知识库控制器
 * 入口：/api/agent/rag/*
 *
 * 把「关键词 RAG」包装成知识库能力：
 *   - query  检索增强问答（检索本地游记 → 拼进 prompt → DeepSeek 生成）
 *   - status 知识库状态（数据量、可用性）
 *   - export 导出知识库为 markdown（供 AnythingLLM 等外部知识库导入）
 *   - sync   知识同步（dryRun 预演 / 实际导出）
 *
 * 检索内核复用 BlogService.searchForRag（MySQL LIKE 关键词检索）。
 */
@Slf4j
@RestController
@RequestMapping("/api/agent/rag")
@RequiredArgsConstructor
public class AgentRagController {

    private final BlogService blogService;
    private final DeepSeekService deepSeekService;

    /**
     * RAG 检索增强问答
     * POST /api/agent/rag/query {userId, query, topK?, scene?}
     */
    @PostMapping("/query")
    public R query(@RequestBody Map<String, Object> req) {
        try {
            String query = strVal(req, "query");
            if (query == null || query.trim().isEmpty()) {
                return R.error("缺少 query");
            }
            int topK = toInt(req.get("topK"), 3);

            // 1. 关键词提取（简单分词，按空格/标点切分，过滤停用词）
            List<String> keywords = extractKeywords(query);

            // 2. 检索本地游记
            List<Map<String, Object>> sources = blogService.searchForRag(keywords, 0, topK);

            // 3. 拼 RAG 上下文
            StringBuilder ragContext = new StringBuilder();
            if (sources != null && !sources.isEmpty()) {
                ragContext.append("以下是本平台真实用户的旅行经验（仅供参考）：\n");
                for (Map<String, Object> src : sources) {
                    ragContext.append("【").append(src.get("title")).append("】")
                              .append(src.get("authorName")).append("\n")
                              .append(src.get("excerpt")).append("\n\n");
                }
            }

            // 4. 生成回答
            String systemPrompt = "你是「步履不停」旅行小程序的智能助手。请结合提供的平台真实用户经验回答，"
                    + "若经验不足则基于常识补充，但不要编造具体数据。用自然、像真人聊天的中文回答。";
            String userPrompt = ragContext.length() > 0
                    ? ragContext + "用户问题：" + query
                    : query;
            String answer = deepSeekService.chat(systemPrompt, userPrompt);

            Map<String, Object> data = new HashMap<>();
            data.put("answer", answer);
            data.put("sources", sources != null ? sources : Collections.emptyList());
            data.put("keywords", keywords);
            return R.success(data);
        } catch (Exception e) {
            log.error("RAG 查询失败", e);
            return R.error("RAG 查询失败：" + e.getMessage());
        }
    }

    /**
     * 知识库状态
     * GET /api/agent/rag/status
     */
    @GetMapping("/status")
    public R status() {
        try {
            long blogCount = blogService.count();
            Map<String, Object> data = new HashMap<>();
            data.put("engine", "keyword-like (MySQL)");
            data.put("blogCount", blogCount);
            data.put("available", blogCount > 0);
            data.put("note", "当前为关键词 RAG，未接入向量检索");
            return R.success(data);
        } catch (Exception e) {
            log.error("查询 RAG 状态失败", e);
            return R.error("查询失败：" + e.getMessage());
        }
    }

    /**
     * 导出知识库为 markdown（供 AnythingLLM 等外部知识库导入）
     * POST /api/agent/rag/export {format?, blogLimit?}
     */
    @PostMapping("/export")
    public R export(@RequestBody Map<String, Object> req) {
        try {
            int blogLimit = toInt(req.get("blogLimit"), 50);
            // 检索最近的高质量游记（用空关键词会返回空，这里改为遍历导出）
            // 简化：导出所有游记的标题+摘要
            List<Map<String, Object>> blogs = blogService.searchForRag(
                    Arrays.asList("游记", "攻略", "旅行"), 0, blogLimit);

            StringBuilder md = new StringBuilder();
            md.append("# 步履不停 · 旅行知识库\n\n");
            md.append("> 由 Agent RAG 导出，供 AnythingLLM 等外部知识库导入\n\n");
            if (blogs == null || blogs.isEmpty()) {
                md.append("（暂无可用游记数据）\n");
            } else {
                for (Map<String, Object> b : blogs) {
                    md.append("## ").append(b.get("title")).append("\n\n")
                      .append("- 地点：").append(b.get("location")).append("\n")
                      .append("- 作者：").append(b.get("authorName")).append("\n")
                      .append("- 点赞：").append(b.get("liked")).append("\n\n")
                      .append(b.get("excerpt")).append("\n\n---\n\n");
                }
            }

            Map<String, Object> data = new HashMap<>();
            data.put("format", "markdown");
            data.put("content", md.toString());
            data.put("count", blogs != null ? blogs.size() : 0);
            return R.success(data);
        } catch (Exception e) {
            log.error("RAG 导出失败", e);
            return R.error("导出失败：" + e.getMessage());
        }
    }

    /**
     * 知识库同步（dryRun 预演 / 实际导出）
     * POST /api/agent/rag/sync {dryRun?, blogLimit?}
     */
    @PostMapping("/sync")
    public R sync(@RequestBody Map<String, Object> req) {
        try {
            boolean dryRun = req.get("dryRun") == null || Boolean.parseBoolean(String.valueOf(req.get("dryRun")));
            int blogLimit = toInt(req.get("blogLimit"), 50);
            long total = blogService.count();

            Map<String, Object> data = new HashMap<>();
            data.put("dryRun", dryRun);
            data.put("totalBlogs", total);
            data.put("toSync", Math.min(total, blogLimit));
            data.put("status", dryRun ? "预演完成（未实际同步）" : "同步完成");
            data.put("note", "当前 RAG 为本地关键词检索，无需外部同步；此接口为 AnythingLLM 对接预留");
            return R.success(data);
        } catch (Exception e) {
            log.error("RAG 同步失败", e);
            return R.error("同步失败：" + e.getMessage());
        }
    }

    // ==================== 辅助方法 ====================

    /** 从查询中提取关键词（简单分词 + 停用词过滤） */
    private List<String> extractKeywords(String query) {
        String[] stopWords = {"我", "想", "去", "的", "了", "在", "有", "什么", "哪些", "怎么",
                "一下", "那些", "比较", "还有", "请问", "呢", "吗", "吧"};
        Set<String> stopSet = new HashSet<>(Arrays.asList(stopWords));
        String[] words = query.replaceAll("[，。？！、,?!\\s]+", " ").split(" ");
        List<String> result = new ArrayList<>();
        for (String w : words) {
            String kw = w.trim();
            if (kw.length() >= 2 && !stopSet.contains(kw)) {
                result.add(kw);
            }
            if (result.size() >= 4) break;
        }
        return result;
    }

    private String strVal(Map<String, Object> m, String k) {
        Object v = m.get(k);
        return v == null ? null : v.toString();
    }

    private int toInt(Object v, int def) {
        if (v == null) return def;
        try { return ((Number) v).intValue(); }
        catch (Exception e) { try { return Integer.parseInt(v.toString()); }
        catch (Exception ex) { return def; } }
    }
}
