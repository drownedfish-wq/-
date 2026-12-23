package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.service.BudgetService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/budget")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    /**
     * POST /budget/estimate — 首次预算估算
     * 请求体: { city, days, persons, theme }
     */
    @PostMapping("/estimate")
    public R estimate(@RequestBody Map<String, Object> req) {
        String city    = (String) req.getOrDefault("city", "");
        int    days    = toInt(req.get("days"),    3);
        int    persons = toInt(req.get("persons"), 2);
        String theme   = (String) req.getOrDefault("theme", "couple");
        Map<String, Object> result = budgetService.estimate(city, days, persons, theme);
        return R.success(result);
    }

    /**
     * POST /budget/recalculate — 用户调整人数/天数后重算（逻辑同 estimate，语义更清晰）
     */
    @PostMapping("/recalculate")
    public R recalculate(@RequestBody Map<String, Object> req) {
        String city    = (String) req.getOrDefault("city", "");
        int    days    = toInt(req.get("days"),    3);
        int    persons = toInt(req.get("persons"), 2);
        String theme   = (String) req.getOrDefault("theme", "couple");
        Map<String, Object> result = budgetService.estimate(city, days, persons, theme);
        return R.success(result);
    }

    private int toInt(Object v, int def) {
        if (v == null) return def;
        try { return ((Number) v).intValue(); } catch (Exception e) {
            try { return Integer.parseInt(v.toString()); } catch (Exception ex) { return def; }
        }
    }
}
