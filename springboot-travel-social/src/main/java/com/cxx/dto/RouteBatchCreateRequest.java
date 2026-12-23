package com.cxx.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class RouteBatchCreateRequest {
    private Long userId;
    private Long sessionId;
    private List<Map<String, Object>> routes;
}
