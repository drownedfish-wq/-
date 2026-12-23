package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("activity_apply")
@ApiModel("结伴申请实体类")
public class ActivityApply {
    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("主键")
    private Long id;
    @ApiModelProperty("申请人id")
    private Long applyUserId;
    @TableField(exist = false)
    @ApiModelProperty("用户名")
    private String username;
    @ApiModelProperty("用户头像")
    @TableField(exist = false)
    private String avatar;
    @ApiModelProperty("申请活动id")
    private Long applyActivityId;
    @ApiModelProperty("活动发起人id")
    private Long activityUserId;
    @ApiModelProperty("申请人联系方式")
    private String telephone;
    @ApiModelProperty("申请人个人介绍(申请原因)")
    private String introduce;
    @ApiModelProperty("申请人性别")
    private String sex;
    @ApiModelProperty("是否同意(0表示待审核 1表示同意 2表示拒绝)发起人操作")
    private Boolean agree;
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty("申请时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime;
}
