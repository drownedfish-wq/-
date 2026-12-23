package com.cxx.service;

import java.util.Map;

/**
 * 节假日服务接口
 */
public interface HolidayService {

    /**
     * 查询指定日期起 days 天内的节假日情况
     *
     * @param date 开始日期，格式 yyyy-MM-dd
     * @param days 查询范围天数（默认7）
     * @return 包含 holidays 列表、totalHolidayDays、isPeakSeason 的 Map
     */
    Map<String, Object> checkHolidays(String date, int days);
}
