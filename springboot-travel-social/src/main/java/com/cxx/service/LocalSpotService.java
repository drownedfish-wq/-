package com.cxx.service;

import java.util.List;
import java.util.Map;

public interface LocalSpotService {

    /**
     * 检索本地小众地点
     * @param city         目标城市（可空）
     * @param keyword      关键词（可空）
     * @param category     类别过滤（可空）
     * @param limit        返回数量，默认5
     * @param featuredOnly 是否只返回精选
     * @return 含 total / items / aiContext 的 Map
     */
    Map<String, Object> search(String city, String keyword, String category, int limit, boolean featuredOnly);

    /**
     * 申请本地向导认证
     * @param userId  用户ID
     * @param city    擅长城市
     * @param intro   个人简介
     * @param blogIds 代表作游记ID列表
     * @return 申请结果信息
     */
    Map<String, Object> applyGuide(Long userId, String city, String intro, List<Long> blogIds);

    /**
     * 查询用户认证状态
     * @param userId 用户ID
     * @return 状态信息 Map
     */
    Map<String, Object> getGuideStatus(Long userId);
}
