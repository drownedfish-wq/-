package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.List;

/**
 * &#064;Title:  Group
 * &#064;Author  cxx
 * &#064;Package  com.cxx.entity
 * &#064;Date  2024/4/2 18:53
 * &#064;description:群聊
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("group_chat")
public class GroupChat {
    @TableId(value = "id")
    private String id;
    private Long ownerId;//群主ID
    @JsonIgnore
    private Long activityId;//活动ID
    private String name;//群名称
    private String avatar;//群头像
    @TableField(exist = false)//加入群聊的用户ID
    private List<String> userList;
    @ApiModelProperty("创建时间")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;//创建时间
}
