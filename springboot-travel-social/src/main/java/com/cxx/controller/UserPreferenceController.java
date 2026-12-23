package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.entity.UserPreference;
import com.cxx.service.UserPreferenceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 用户旅行偏好控制器
 */
@Slf4j
@RestController
@RequestMapping("/user/preference")
@Api(tags = "用户旅行偏好")
@RequiredArgsConstructor
public class UserPreferenceController {

    private final UserPreferenceService userPreferenceService;

    /**
     * 获取用户偏好（优先读快照，过期则重算）
     *
     * @param userId  用户ID
     * @param refresh 是否强制刷新，默认 false
     */
    @GetMapping("/{userId}")
    @ApiOperation("获取用户旅行偏好快照")
    public R getPreference(
            @ApiParam("用户ID") @PathVariable Long userId,
            @ApiParam("是否强制刷新") @RequestParam(required = false, defaultValue = "false") boolean refresh) {
        log.info("[UserPreference] 获取偏好, userId={}, refresh={}", userId, refresh);
        UserPreference pref = userPreferenceService.getPreference(userId, refresh);
        if (pref == null || (pref.getAiSummary() == null || pref.getAiSummary().isEmpty())) {
            // 无数据（冷启动用户）
            return R.success(null);
        }
        return R.success(pref);
    }

    /**
     * 主动触发偏好刷新（内部调用 / 测试用）
     */
    @PostMapping("/refresh/{userId}")
    @ApiOperation("触发偏好快照刷新")
    public R refreshPreference(@ApiParam("用户ID") @PathVariable Long userId) {
        log.info("[UserPreference] 手动刷新偏好, userId={}", userId);
        UserPreference pref = userPreferenceService.calcAndSave(userId);
        return R.success(pref);
    }
}
