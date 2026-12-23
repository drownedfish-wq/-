package com.cxx.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RouteGenerateRequest {
    private Long userId;
    private Long sessionId;
    private String question;
    private String startCity;
    private String destination;
    private Integer days;
    private BigDecimal budget;
    private List<String> preferences;
    private Integer count;
}
