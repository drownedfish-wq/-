package com.cxx.entity;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("路线实体类")
public class Route {
    private Long id;
    private String title;
    private String destination;
    private Integer days;
    private Integer nights;
    private String travelType;
    private String type;
    private String image;
    private BigDecimal price;
    private String features;
    private String highlights;
    private String itinerary;
    private String cost;
    private String notice;
    private String source;
    private String createdBy;
    private String tags;
    private String routeDetail;
    private String relatedFoodIds;
    private String relatedHotelIds;
    private String relatedPoiIds;
    private Long aiSessionId;
    private String requestKey;
    private Integer status;
    private Date createTime;
    private Date updateTime;
}
