package com.cxx.controller;

import com.cxx.dto.ItineraryGenerateRequest;
import com.cxx.dto.RouteGenerateRequest;
import com.cxx.entity.R;
import com.cxx.service.DeepSeekService;
import com.cxx.service.RouteAiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class RouteAiController {

    private final RouteAiService routeAiService;
    private final DeepSeekService deepSeekService;

    @PostMapping("/route/generate")
    public R generate(@RequestBody RouteGenerateRequest request) {
        try {
            return R.success(routeAiService.generateRoutes(request));
        } catch (Exception e) {
            log.error("generate ai route failed", e);
            return R.error("AI route generate failed: " + e.getMessage());
        }
    }

    @PostMapping("/itinerary/generate")
    public R generateItinerary(@RequestBody ItineraryGenerateRequest request) {
        try {
            String destination = safeText(request.getDestination(), "中国");
            int days = request.getDays() == null || request.getDays() <= 0 ? 3 : request.getDays();
            String title = safeText(request.getTitle(), destination + " " + days + "天行程");
            String travelType = safeText(request.getTravelType(), "自由行");
            String theme = safeText(request.getTheme(), "深度体验");
            String highlights = request.getHighlights() == null || request.getHighlights().isEmpty()
                    ? "无"
                    : String.join("、", request.getHighlights());
            String extra = safeText(request.getExtra(), "");

            String systemPrompt = "你是专业旅行规划师，请输出中文、结构清晰、可直接执行的日程安排。";
            String userPrompt = "请基于以下信息生成逐日行程：\n"
                    + "路线标题：" + title + "\n"
                    + "目的地：" + destination + "\n"
                    + "天数：" + days + "天\n"
                    + "旅行方式：" + travelType + "\n"
                    + "旅行主题：" + theme + "\n"
                    + "路线亮点：" + highlights + "\n"
                    + (extra.isEmpty() ? "" : ("补充要求：" + extra + "\n"))
                    + "输出要求：\n"
                    + "1. 按 Day1/Day2... 输出。\n"
                    + "2. 每天包含上午/下午/晚上安排。\n"
                    + "3. 每天给出景点、美食、交通建议与预算参考。\n"
                    + "4. 最后给出整体预算和注意事项。";

            String content = deepSeekService.chat(systemPrompt, userPrompt);

            return R.success(Map.of(
                    "content", content,
                    "title", title,
                    "destination", destination,
                    "days", days
            ));
        } catch (Exception e) {
            log.error("generate itinerary failed", e);
            return R.error("AI itinerary generate failed: " + e.getMessage());
        }
    }

    private String safeText(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
