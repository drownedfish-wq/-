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
 * 行程协作成员实体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("行程协作成员")
@TableName("itinerary_collab_member")
public class ItineraryCollabMember {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("协作房间ID")
    private Long roomId;

    @ApiModelProperty("成员用户ID")
    private Long userId;

    @ApiModelProperty("角色：owner/member")
    private String role;

    @ApiModelProperty("用户昵称快照")
    private String nickname;

    @ApiModelProperty("用户头像快照")
    private String avatar;

    @ApiModelProperty("该成员的偏好输入原文（所有发言拼接）")
    private String preferenceInput;

    @ApiModelProperty("加入时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date joinTime;
}
