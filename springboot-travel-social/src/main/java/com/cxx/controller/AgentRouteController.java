package com.cxx.controller;

import com.cxx.dto.RouteGenerateRequest;
import com.cxx.entity.R;
import com.cxx.service.RouteAiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Agent 路线控制器
 * 入口：/api/agent/route/*
 *
 *   - recommend      路线推荐（基于问题/目的地生成多条路线）
 *   - generate-draft 路线草稿生成（等价于 recommend，输出结构化路线）
 *
 * 复用 RouteAiService.generateRoutes（已内置 AI 生成 + 本地数据回退）。
 */
@Slf4j
@RestController
@RequestMapping("/api/agent/route")
@RequiredArgsConstructor
public class AgentRouteController {

    private final RouteAiService routeAiService;

    /** 路线推荐：POST /api/agent/route/recommend {userId, message, context?} */
    @PostMapping("/recommend")
    public R recommend(@RequestBody Map<String, Object> req) {
        try {
            String message = strVal(req, "message");
            String userId = strVal(req, "userId");
            Map<String, Object> context = req.get("context") instanceof Map
                    ? (Map<String, Object>) req.get("context") : new HashMap<>();

            RouteGenerateRequest request = new RouteGenerateRequest();
            request.setUserId(parseLong(userId));
            request.setQuestion(message);
            request.setDestination(strVal(context, "destination"));
            request.setStartCity(strVal(context, "startCity"));
            request.setDays(toInt(context.get("days"), 3));
            request.setCount(toInt(context.get("count"), 3));
            Object budget = context.get("budget");
            if (budget != null) {
                try { request.setBudget(new BigDecimal(String.valueOf(budget))); } catch (Exception ignore) {}
            }
            Object prefs = context.get("preferences");
            if (prefs instanceof List) {
                List<String> list = new ArrayList<>();
                for (Object p : (List<?>) prefs) list.add(String.valueOf(p));
                request.setPreferences(list);
            }

            Map<String, Object> result = routeAiService.generateRoutes(request);
            result.put("recommendText", "已为你生成 " + result.get("routes") != null
                    ? String.valueOf(((List<?>) result.getOrDefault("routes", List.of())).size()) + " 条路线"
                    : "0 条路线");
            return R.success(result);
        } catch (Exception e) {
            log.error("路线推荐失败", e);
            return R.error("路线推荐失败：" + e.getMessage());
        }
    }

    /** 路线草稿生成：POST /api/agent/route/generate-draft */
    @PostMapping("/generate-draft")
    public R generateDraft(@RequestBody Map<String, Object> req) {
        try {
            String question = strVal(req, "question");
            if (question == null) question = strVal(req, "message");
            String userId = strVal(req, "userId");

            RouteGenerateRequest request = new RouteGenerateRequest();
            request.setUserId(parseLong(userId));
            request.setQuestion(question);
            request.setDestination(strVal(req, "destination"));
            request.setStartCity(strVal(req, "startCity"));
            request.setDays(toInt(req.get("days"), 3));
            request.setCount(toInt(req.get("count"), 3));
            Object budget = req.get("budget");
            if (budget != null) {
                try { request.setBudget(new BigDecimal(String.valueOf(budget))); } catch (Exception ignore) {}
            }
            Object prefs = req.get("preferences");
            if (prefs instanceof List) {
                List<String> list = new ArrayList<>();
                for (Object p : (List<?>) prefs) list.add(String.valueOf(p));
                request.setPreferences(list);
            }

            return R.success(routeAiService.generateRoutes(request));
        } catch (Exception e) {
            log.error("路线草稿生成失败", e);
            return R.error("路线草稿生成失败：" + e.getMessage());
        }
    }

    // ==================== 辅助方法 ====================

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

    private Long parseLong(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try { return Long.parseLong(s.trim()); } catch (Exception e) { return null; }
    }
}
