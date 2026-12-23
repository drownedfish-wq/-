package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

/**
 * 行程协作房间实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("行程协作房间")
@TableName("itinerary_collab_room")
public class ItineraryCollabRoom {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("6位邀请码")
    private String inviteCode;

    @ApiModelProperty("关联的行程ID（AI生成后填入）")
    private Long itineraryId;

    @ApiModelProperty("创建者用户ID")
    private Long creatorId;

    @ApiModelProperty("协作主题")
    private String title;

    @ApiModelProperty("目的地")
    private String destination;

    @ApiModelProperty("行程天数")
    private Integer days;

    @ApiModelProperty("最大成员数")
    private Integer maxMembers;

    @ApiModelProperty("状态：1规划中 2已生成行程 3已结束")
    private Integer status;

    @ApiModelProperty("AI综合所有成员偏好的摘要")
    private String aiSummary;

    @ApiModelProperty("邀请码过期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date expireAt;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty("更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
