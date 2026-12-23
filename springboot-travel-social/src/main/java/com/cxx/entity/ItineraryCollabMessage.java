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
 * 行程协作房间消息实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("行程协作消息")
@TableName("itinerary_collab_message")
public class ItineraryCollabMessage {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("协作房间ID")
    private Long roomId;

    @ApiModelProperty("发言用户ID（0=AI/系统）")
    private Long userId;

    @ApiModelProperty("消息角色：user/ai/system")
    private String role;

    @ApiModelProperty("消息内容")
    private String content;

    @ApiModelProperty("消息类型：text/ai-plan/system")
    private String msgType;

    @ApiModelProperty("发言用户昵称快照")
    private String nickname;

    @ApiModelProperty("发言用户头像快照")
    private String avatar;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
}
