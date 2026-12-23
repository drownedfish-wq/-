package com.cxx.service.impl;

import com.cxx.entity.HolidayConfig;
import com.cxx.mapper.HolidayConfigMapper;
import com.cxx.service.HolidayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 节假日服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class HolidayServiceImpl implements HolidayService {

    private final HolidayConfigMapper holidayConfigMapper;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

    @Override
    public Map<String, Object> checkHolidays(String date, int days) {
        try {
            LocalDate start = LocalDate.parse(date, FMT);
            LocalDate end = start.plusDays(Math.max(days - 1, 0));

            List<HolidayConfig> configs = holidayConfigMapper.selectByDateRange(
                    start.format(FMT), end.format(FMT));

            List<Map<String, Object>> holidays = configs.stream().map(h -> {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("date",      h.getHolidayDate() != null ? SDF.format(h.getHolidayDate()) : date);
                item.put("name",      h.getHolidayName());
                item.put("isHoliday", h.getIsHoliday());
                item.put("peakLevel", h.getPeakLevel());
                item.put("tip",       h.getTip());
                return item;
            }).collect(Collectors.toList());

            long totalHolidayDays = configs.stream()
                    .filter(h -> Boolean.TRUE.equals(h.getIsHoliday())).count();

            boolean isPeakSeason = configs.stream()
                    .anyMatch(h -> h.getPeakLevel() != null && h.getPeakLevel() >= 2);

            int maxPeakLevel = configs.stream()
                    .filter(h -> h.getPeakLevel() != null)
                    .mapToInt(HolidayConfig::getPeakLevel)
                    .max().orElse(1);

            List<String> tips = configs.stream()
                    .filter(h -> h.getTip() != null && !h.getTip().isEmpty())
                    .map(HolidayConfig::getTip)
                    .distinct().collect(Collectors.toList());

            String holidayNames = configs.stream()
                    .filter(h -> Boolean.TRUE.equals(h.getIsHoliday()))
                    .map(HolidayConfig::getHolidayName)
                    .distinct().collect(Collectors.joining("、"));

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("holidays",         holidays);
            result.put("totalHolidayDays", totalHolidayDays);
            result.put("isPeakSeason",     isPeakSeason);
            result.put("peakLevel",        maxPeakLevel);
            result.put("holidayNames",     holidayNames.isEmpty() ? null : holidayNames);
            result.put("tips",             tips);
            return result;

        } catch (Exception e) {
            log.error("节假日查询异常, date={}, days={}", date, days, e);
            Map<String, Object> fallback = new LinkedHashMap<>();
            fallback.put("holidays",         Collections.emptyList());
            fallback.put("totalHolidayDays", 0);
            fallback.put("isPeakSeason",     false);
            fallback.put("peakLevel",        1);
            fallback.put("holidayNames",     null);
            fallback.put("tips",             Collections.emptyList());
            return fallback;
        }
    }
}
