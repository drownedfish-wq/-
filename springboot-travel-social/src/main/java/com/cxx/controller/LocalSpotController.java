package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.service.LocalSpotService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class LocalSpotController {

    private final LocalSpotService localSpotService;

    /**
     * GET /local-spot/search — 小众地点检索
     */
    @GetMapping("/local-spot/search")
    public R search(
        @RequestParam(required = false) String city,
        @RequestParam(required = false) String keyword,
        @RequestParam(required = false) String category,
        @RequestParam(defaultValue = "5") int limit,
        @RequestParam(defaultValue = "false") boolean featuredOnly
    ) {
        return R.success(localSpotService.search(city, keyword, category, limit, featuredOnly));
    }

    /**
     * POST /local-guide/apply — 申请本地向导认证
     * 请求体: { userId, city, intro, blogIds }
     */
    @PostMapping("/local-guide/apply")
    public R applyGuide(@RequestBody Map<String, Object> req) {
        Long userId = toLong(req.get("userId"));
        String city  = (String) req.getOrDefault("city", "");
        String intro = (String) req.getOrDefault("intro", "");
        if (userId == null || city.isEmpty()) {
            return R.error("userId 和 city 不能为空");
        }
        @SuppressWarnings("unchecked")
        List<Long> blogIds = (List<Long>) req.getOrDefault("blogIds", List.of());
        return R.success(localSpotService.applyGuide(userId, city, intro, blogIds));
    }

    /**
     * GET /local-guide/status/{userId} — 查询认证状态
     */
    @GetMapping("/local-guide/status/{userId}")
    public R guideStatus(@PathVariable Long userId) {
        return R.success(localSpotService.getGuideStatus(userId));
    }

    private Long toLong(Object v) {
        if (v == null) return null;
        try { return ((Number) v).longValue(); }
        catch (Exception e) {
            try { return Long.parseLong(v.toString()); }
            catch (Exception ex) { return null; }
        }
    }
}
