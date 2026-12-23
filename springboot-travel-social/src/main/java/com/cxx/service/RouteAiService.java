package com.cxx.service;

import com.cxx.dto.RouteGenerateRequest;

import java.util.List;
import java.util.Map;

public interface RouteAiService {
    Map<String, Object> generateRoutes(RouteGenerateRequest request);

    Map<String, Object> batchCreateByAI(Long userId, Long sessionId, List<Map<String, Object>> routes);
}
