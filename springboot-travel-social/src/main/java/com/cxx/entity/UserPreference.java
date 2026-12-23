package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户旅行偏好快照实体类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("用户旅行偏好快照")
@TableName("user_preference")
public class UserPreference implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("偏好标签 JSON数组，如[\"海边\",\"亲子\",\"美食\"]")
    private String tags;

    @ApiModelProperty("去过的城市 JSON数组，如[\"三亚\",\"厦门\"]")
    private String visitedCities;

    @ApiModelProperty("最近一次出行城市")
    private String lastTripCity;

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @ApiModelProperty("最近一次出行日期")
    private Date lastTripDate;

    @ApiModelProperty("消费水平: low/mid/high/luxury")
    private String spendingLevel;

    @ApiModelProperty("旅行风格摘要，自然语言描述")
    private String travelStyle;

    @ApiModelProperty("供注入AI的用户画像摘要文本")
    private String aiSummary;

    @ApiModelProperty("数据版本号，行为变化时+1")
    private Integer dataVersion;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty("快照过期时间")
    private Date expireAt;

    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty("创建时间")
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ApiModelProperty("更新时间")
    private Date updateTime;
}
