package com.cxx.dto;

import lombok.Data;

import java.util.List;

@Data
public class ItineraryGenerateRequest {
    private String userId;
    private Long sessionId;
    private Long routeId;
    private String title;
    private String destination;
    private Integer days;
    private Integer nights;
    private String travelType;
    private String theme;
    private List<String> highlights;
    private String extra;
}

