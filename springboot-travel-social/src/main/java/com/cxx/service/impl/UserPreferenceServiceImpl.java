package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.UserPreference;
import com.cxx.mapper.UserPreferenceMapper;
import com.cxx.service.UserPreferenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户旅行偏好 ServiceImpl
 * 核心逻辑：从 blog / hotel_order / checkout_order / user_like_blog 四张表
 * 聚合分析用户旅行偏好标签，生成 AI 注入摘要
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserPreferenceServiceImpl
        extends ServiceImpl<UserPreferenceMapper, UserPreference>
        implements UserPreferenceService {

    private final UserPreferenceMapper userPreferenceMapper;

    // 快照有效期（天）
    private static final int SNAPSHOT_VALID_DAYS = 7;

    // 海边城市关键词（用于标签推导）
    private static final Set<String> SEASIDE_CITIES = new HashSet<>(Arrays.asList(
            "三亚", "厦门", "青岛", "海口", "北海", "舟山", "威海", "烟台", "大连", "湛江", "珠海", "深圳"
    ));

    // 消费水平分档阈值（元，订单均价）
    private static final double LEVEL_LOW = 100;
    private static final double LEVEL_HIGH = 500;
    private static final double LEVEL_LUXURY = 2000;

    // ==========================================================

    @Override
    public UserPreference getPreference(Long userId, boolean refresh) {
        UserPreference existing = getOne(
                new LambdaQueryWrapper<UserPreference>().eq(UserPreference::getUserId, userId)
        );

        if (!refresh && existing != null && existing.getExpireAt() != null
                && existing.getExpireAt().after(new Date())) {
            // 快照有效，直接返回
            return existing;
        }
        // 过期或不存在 → 重新计算
        return calcAndSave(userId);
    }

    @Override
    public UserPreference calcAndSave(Long userId) {
        log.info("[UserPreference] 开始计算用户偏好, userId={}", userId);
        try {
            Set<String> tagSet = new LinkedHashSet<>();

            // ---- 1. 分析 blog（游历地点 + 兴趣标签）----
            List<String> visitedCities = userPreferenceMapper.selectVisitedCitiesByUserId(userId);
            if (visitedCities == null) visitedCities = new ArrayList<>();

            // 游历地点中含海边城市 → 标签"海边"
            boolean hasSeaside = visitedCities.stream().anyMatch(SEASIDE_CITIES::contains);
            if (hasSeaside) tagSet.add("海边");

            // blog 自身标签高频词
            List<String> blogTags = userPreferenceMapper.selectTopTagsByUserId(userId);
            if (blogTags != null) tagSet.addAll(blogTags);

            // 点赞博客的高频标签
            List<String> likedTags = userPreferenceMapper.selectLikedBlogTopTagsByUserId(userId);
            if (likedTags != null) tagSet.addAll(likedTags);

            // ---- 2. 分析 hotel_order（住宿偏好）----
            List<String> hotelCities = userPreferenceMapper.selectHotelCitiesByUserId(userId);
            if (hotelCities != null) {
                // 将酒店城市并入 visitedCities（去重）
                Set<String> allCities = new LinkedHashSet<>(visitedCities);
                allCities.addAll(hotelCities);
                visitedCities = new ArrayList<>(allCities);
                // 再次检测海边
                if (!hasSeaside && hotelCities.stream().anyMatch(SEASIDE_CITIES::contains)) {
                    tagSet.add("海边");
                }
            }

            Map<String, Object> hotelPref = userPreferenceMapper.selectHotelPreferenceByUserId(userId);
            String spendingLevel = "mid";
            if (hotelPref != null) {
                Object guestAvg = hotelPref.get("guestAvg");
                if (guestAvg != null) {
                    double avg = Double.parseDouble(guestAvg.toString());
                    if (avg > 2) tagSet.add("亲子/团队");
                }
                Object highStarRatio = hotelPref.get("highStarRatio");
                if (highStarRatio != null) {
                    double ratio = Double.parseDouble(highStarRatio.toString());
                    if (ratio > 0.5) tagSet.add("高端住宿");
                }
            }

            // ---- 3. 分析 checkout_order（消费水平）----
            Map<String, Object> spending = userPreferenceMapper.selectSpendingLevelByUserId(userId);
            if (spending != null && spending.get("avgPrice") != null) {
                double avg = Double.parseDouble(spending.get("avgPrice").toString());
                if (avg >= LEVEL_LUXURY)       spendingLevel = "luxury";
                else if (avg >= LEVEL_HIGH)    spendingLevel = "high";
                else if (avg < LEVEL_LOW)      spendingLevel = "low";
                else                           spendingLevel = "mid";
                // 平台购买美食类商品 → 标签"美食"
                Object hasFoodItem = spending.get("hasFoodItem");
                if (hasFoodItem != null && "1".equals(hasFoodItem.toString())) {
                    tagSet.add("美食");
                }
            }

            // ---- 4. 最近一次出行 ----
            Map<String, Object> lastTrip = userPreferenceMapper.selectLastTripByUserId(userId);
            String lastTripCity = null;
            Date lastTripDate = null;
            if (lastTrip != null) {
                lastTripCity = (String) lastTrip.get("location");
                lastTripDate = (Date) lastTrip.get("createTime");
            }

            // ---- 5. 组装 aiSummary ----
            List<String> tagList = new ArrayList<>(tagSet);
            String tagsJson = "[" + tagList.stream().map(t -> "\"" + t + "\"").collect(Collectors.joining(",")) + "]";
            List<String> top5Cities = visitedCities.stream().distinct().limit(5).collect(Collectors.toList());
            String citiesJson = "[" + top5Cities.stream().map(c -> "\"" + c + "\"").collect(Collectors.joining(",")) + "]";

            String spendingLabel = spendingLevelLabel(spendingLevel);
            String aiSummary = buildAiSummary(tagList, top5Cities, lastTripCity, lastTripDate, spendingLabel);

            // ---- 6. 持久化 ----
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, SNAPSHOT_VALID_DAYS);

            UserPreference pref = UserPreference.builder()
                    .userId(userId)
                    .tags(tagsJson)
                    .visitedCities(citiesJson)
                    .lastTripCity(lastTripCity)
                    .lastTripDate(lastTripDate)
                    .spendingLevel(spendingLevel)
                    .travelStyle(aiSummary)
                    .aiSummary(aiSummary)
                    .dataVersion(1)
                    .expireAt(cal.getTime())
                    .build();

            // upsert：若存在则更新，否则插入
            UserPreference old = getOne(new LambdaQueryWrapper<UserPreference>().eq(UserPreference::getUserId, userId));
            if (old != null) {
                pref.setId(old.getId());
                pref.setDataVersion(old.getDataVersion() == null ? 1 : old.getDataVersion() + 1);
                updateById(pref);
            } else {
                save(pref);
            }

            log.info("[UserPreference] 计算完成, userId={}, tags={}", userId, tagsJson);
            return pref;
        } catch (Exception e) {
            log.error("[UserPreference] 计算失败, userId={}", userId, e);
            // 返回空偏好，不影响正常聊天
            return UserPreference.builder().userId(userId).aiSummary("").build();
        }
    }

    @Override
    @Async
    public void markDirty(Long userId) {
        // 将快照过期时间设为过去，使下次进入 AI 页时强制刷新
        UserPreference old = getOne(new LambdaQueryWrapper<UserPreference>().eq(UserPreference::getUserId, userId));
        if (old != null) {
            old.setExpireAt(new Date(0)); // 1970-01-01，永远过期
            updateById(old);
            log.debug("[UserPreference] 标记为待刷新, userId={}", userId);
        }
    }

    // ==================== 私有辅助方法 ====================

    private String spendingLevelLabel(String level) {
        switch (level) {
            case "luxury": return "高端奢华";
            case "high":   return "中高档";
            case "low":    return "经济实惠";
            default:       return "中等";
        }
    }

    private String buildAiSummary(List<String> tags, List<String> cities,
                                   String lastCity, Date lastDate, String spendingLabel) {
        StringBuilder sb = new StringBuilder("用户旅行偏好：");

        if (!tags.isEmpty()) {
            sb.append("喜欢").append(String.join("、", tags)).append("；");
        }
        sb.append("消费档次偏").append(spendingLabel).append("；");
        if (!cities.isEmpty()) {
            sb.append("曾去过").append(String.join("、", cities)).append("；");
        }
        if (lastCity != null) {
            sb.append("最近一次出行是").append(lastCity);
            if (lastDate != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(lastDate);
                sb.append("（").append(cal.get(Calendar.YEAR)).append("年")
                  .append(cal.get(Calendar.MONTH) + 1).append("月）");
            }
            sb.append("。");
        }

        return sb.toString();
    }
}
