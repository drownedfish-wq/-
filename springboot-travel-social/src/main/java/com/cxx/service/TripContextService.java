package com.cxx.service;

import java.util.Map;

/**
 * 行程上下文聚合服务接口
 * 将天气 + 节假日信息聚合为一次调用，供前端和 AI 提示词使用
 */
public interface TripContextService {

    /**
     * 获取出行上下文（天气 + 节假日 + AI 摘要文本）
     *
     * @param city      城市名称
     * @param startDate 出行开始日期，格式 yyyy-MM-dd
     * @param days      行程天数，默认 3
     * @return 聚合结果 Map，包含 city / startDate / days / weather / holiday / aiContext
     */
    Map<String, Object> getTripContext(String city, String startDate, int days);
}
