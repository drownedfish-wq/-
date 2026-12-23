package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

/**
 * &#064;Title:  UserGroup
 * &#064;Author  cxx
 * &#064;Package  com.cxx.entity
 * &#064;Date  2024/4/2 19:06
 * &#064;description:用户与群聊的关系
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserGroup {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String groupId;
    @ApiModelProperty("入群时间")
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;//入群时间
}
