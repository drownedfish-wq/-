package com.cxx.service.impl;

import com.cxx.service.HolidayService;
import com.cxx.service.TripContextService;
import com.cxx.service.WeatherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 行程上下文聚合服务实现
 * 内部并行调用 WeatherService + HolidayService，组装 aiContext 自然语言摘要
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TripContextServiceImpl implements TripContextService {

    private final WeatherService  weatherService;
    private final HolidayService  holidayService;

    @Override
    public Map<String, Object> getTripContext(String city, String startDate, int days) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("city",      city);
        result.put("startDate", startDate);
        result.put("days",      days);

        // ===== 1. 天气数据 =====
        Map<String, Object> weatherSection = new LinkedHashMap<>();
        try {
            // 实时天气
            Map<String, Object> realtimeRaw = weatherService.getRealTimeWeather(city);
            Map<String, Object> current = extractCurrent(realtimeRaw);
            weatherSection.put("current", current);

            // 7 日预报（只取 days 天）
            Map<String, Object> forecastRaw = weatherService.get7DayForecast(city);
            List<Map<String, Object>> forecast = extractForecast(forecastRaw, days);
            weatherSection.put("forecast", forecast);

            // 预警
            Map<String, Object> warningRaw = weatherService.getWeatherWarning(city);
            boolean hasWarning = hasActiveWarning(warningRaw);
            String warningText = hasWarning ? extractWarningText(warningRaw) : null;
            weatherSection.put("hasWarning",  hasWarning);
            weatherSection.put("warningText", warningText);
        } catch (Exception e) {
            log.warn("天气数据获取失败, city={}", city, e);
            weatherSection.put("current",     null);
            weatherSection.put("forecast",    Collections.emptyList());
            weatherSection.put("hasWarning",  false);
            weatherSection.put("warningText", null);
        }
        result.put("weather", weatherSection);

        // ===== 2. 节假日数据 =====
        Map<String, Object> holidaySection;
        try {
            holidaySection = holidayService.checkHolidays(startDate, days);
        } catch (Exception e) {
            log.warn("节假日数据获取失败, startDate={}", startDate, e);
            holidaySection = new LinkedHashMap<>();
            holidaySection.put("isPeakSeason",     false);
            holidaySection.put("totalHolidayDays", 0);
            holidaySection.put("peakLevel",        1);
            holidaySection.put("tips",             Collections.emptyList());
        }
        result.put("holiday", holidaySection);

        // ===== 3. 构建 aiContext 自然语言摘要 =====
        String aiContext = buildAiContext(city, startDate, days, weatherSection, holidaySection);
        result.put("aiContext", aiContext);

        return result;
    }

    // ---- 工具方法 ----

    @SuppressWarnings("unchecked")
    private Map<String, Object> extractCurrent(Map<String, Object> raw) {
        try {
            Object nowObj = raw.get("now");
            if (nowObj instanceof Map) {
                Map<String, Object> now = (Map<String, Object>) nowObj;
                Map<String, Object> cur = new LinkedHashMap<>();
                cur.put("temp",      now.getOrDefault("temp",    "--"));
                cur.put("condition", now.getOrDefault("text",    "未知"));
                cur.put("wind",      String.valueOf(now.getOrDefault("windDir", "")) + String.valueOf(now.getOrDefault("windScale", "")) + "级");
                cur.put("humidity",  now.getOrDefault("humidity", "--"));
                return cur;
            }
        } catch (Exception ignored) {}
        return null;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> extractForecast(Map<String, Object> raw, int days) {
        List<Map<String, Object>> list = new ArrayList<>();
        try {
            Object dailyObj = raw.get("daily");
            if (dailyObj instanceof List) {
                List<?> daily = (List<?>) dailyObj;
                int count = Math.min(days, daily.size());
                for (int i = 0; i < count; i++) {
                    Object item = daily.get(i);
                    if (item instanceof Map) {
                        Map<String, Object> d = (Map<String, Object>) item;
                        Map<String, Object> day = new LinkedHashMap<>();
                        day.put("date",      d.getOrDefault("fxDate",    ""));
                        day.put("high",      d.getOrDefault("tempMax",   "--"));
                        day.put("low",       d.getOrDefault("tempMin",   "--"));
                        day.put("condition", d.getOrDefault("textDay",   "未知"));
                        list.add(day);
                    }
                }
            }
        } catch (Exception ignored) {}
        return list;
    }

    @SuppressWarnings("unchecked")
    private boolean hasActiveWarning(Map<String, Object> raw) {
        try {
            Object warnObj = raw.get("warning");
            if (warnObj instanceof List) {
                return !((List<?>) warnObj).isEmpty();
            }
        } catch (Exception ignored) {}
        return false;
    }

    @SuppressWarnings("unchecked")
    private String extractWarningText(Map<String, Object> raw) {
        try {
            Object warnObj = raw.get("warning");
            if (warnObj instanceof List && !((List<?>) warnObj).isEmpty()) {
                Object first = ((List<?>) warnObj).get(0);
                if (first instanceof Map) {
                    Map<String, Object> w = (Map<String, Object>) first;
                    return w.getOrDefault("typeName", "") + "：" + w.getOrDefault("text", "");
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    @SuppressWarnings("unchecked")
    private String buildAiContext(String city, String startDate, int days,
                                   Map<String, Object> weather, Map<String, Object> holiday) {
        StringBuilder sb = new StringBuilder();
        sb.append("出行时间：").append(startDate).append("，共").append(days).append("天");
        sb.append("，城市：").append(city).append("。");

        // 天气摘要
        Map<String, Object> current = (Map<String, Object>) weather.get("current");
        List<Map<String, Object>> forecast = (List<Map<String, Object>>) weather.get("forecast");
        if (current != null) {
            sb.append("当前天气：").append(current.get("condition"))
              .append("，").append(current.get("temp")).append("℃")
              .append("，").append(current.get("wind")).append("。");
        }
        if (forecast != null && !forecast.isEmpty()) {
            sb.append("行程天气预报：");
            for (Map<String, Object> d : forecast) {
                sb.append(d.get("date")).append("(")
                  .append(d.get("condition")).append(",")
                  .append(d.get("low")).append("~").append(d.get("high")).append("℃) ");
            }
            sb.append("。");
        }
        Boolean hasWarning = (Boolean) weather.getOrDefault("hasWarning", false);
        if (Boolean.TRUE.equals(hasWarning)) {
            sb.append("⚠️天气预警：").append(weather.get("warningText")).append("。");
        }

        // 节假日摘要
        Boolean isPeak = (Boolean) holiday.getOrDefault("isPeakSeason", false);
        Integer peakLevel = (Integer) holiday.getOrDefault("peakLevel", 1);
        String holidayNames = (String) holiday.get("holidayNames");
        List<String> tips = (List<String>) holiday.getOrDefault("tips", Collections.emptyList());
        if (Boolean.TRUE.equals(isPeak) && holidayNames != null) {
            sb.append("节假日：").append(holidayNames)
              .append("，出行高峰等级").append(peakLevel).append("级（满分3级）。");
            if (!tips.isEmpty()) {
                sb.append("出行建议：").append(String.join("；", tips.subList(0, Math.min(3, tips.size())))).append("。");
            }
        } else {
            sb.append("出行期间无重大节假日，人流相对正常。");
        }

        return sb.toString();
    }
}
