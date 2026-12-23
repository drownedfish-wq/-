package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("结伴实体类")
public class Activity {
    @TableId(value = "id",type = IdType.AUTO)
    @ApiModelProperty("主键")
    private Long id;
    @ApiModelProperty(value = "发起人ID",required = true)
    private Long userId;
    @ApiModelProperty(value = "发起人用户名",required = true)
    @TableField(exist = false)
    private String username;
    @TableField(exist = false)
    @ApiModelProperty(value = "发起人头像",required = true)
    private String userAvatar;
    @ApiModelProperty(value = "结伴标题",required = true)
    private String activityTitle;
    @ApiModelProperty(value = "结伴内容",required = true)
    private String activityContent;
    @ApiModelProperty(value = "结伴图片",required = true)
    private String activityImage;
    @ApiModelProperty(value = "结伴地址",required = true)
    private String activityAddress;
    @ApiModelProperty(value = "结伴时间",required = true)
    private String  activityTime;
    @ApiModelProperty(value = "希望人数",required = true)
    private Integer wishCount;
    @TableField(exist = false)
    @ApiModelProperty(value = "参加人数")
    private Long joinCount;
    @TableField(exist = false)
    @ApiModelProperty("参与人头像")
    private List<String> joinUserAvatar;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @ApiModelProperty("修改时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
    @TableLogic
    @ApiModelProperty("逻辑删除")
    private Integer deleted;
}
