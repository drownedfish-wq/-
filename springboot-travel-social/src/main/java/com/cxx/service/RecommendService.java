package com.cxx.service;

import com.cxx.entity.Blog;

import java.util.List;
import java.util.Map;

/**
 * 推荐服务接口
 */
public interface RecommendService {

    /** 原有：个性化博客推荐 */
    List<Blog> userCfRecommend(int userId);

    /**
     * 新增：周边服务推荐（决合摄影师/司机/酒店/美食）
     *
     * @param city  目的地城市（可为null，不过滤）
     * @param types 服务类型，逗号分隔：photographer,driver,taxi,hotel,food
     * @param limit 每类返回数量，默认3
     * @return 包含 services 列表和 totalCount 的 Map
     */
    Map<String, Object> getNearbyServices(String city, String types, int limit);
}
