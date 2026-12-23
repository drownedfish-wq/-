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
 * AI 生成的行程实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("AI行程实体类")
@TableName("ai_itinerary")
public class Itinerary {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("行程标题（目的地+天数）")
    private String title;

    @ApiModelProperty("目的地")
    private String destination;

    @ApiModelProperty("旅行天数")
    private Integer days;

    @ApiModelProperty("旅行主题（海边/山区/文化等）")
    private String theme;

    @ApiModelProperty("预算")
    private String budget;

    @ApiModelProperty("出行人数")
    private Integer people;

    @ApiModelProperty("AI生成的行程内容（完整文本）")
    private String content;

    @ApiModelProperty("封面图URL")
    private String coverImg;

    @ApiModelProperty("所属会话ID（来自AI对话）")
    private Long sessionId;

    @ApiModelProperty("协作房间ID，NULL表示个人行程")
    private Long collabRoomId;

    @ApiModelProperty("是否为协作行程 0否 1是")
    private Integer isCollab;

    @ApiModelProperty("参与协作的用户ID列表，JSON数组")
    private String contributors;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty("逻辑删除")
    @TableLogic
    private Integer deleted;
}
