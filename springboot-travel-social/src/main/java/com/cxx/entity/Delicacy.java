package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
/**
 * &#064;Title:  delicacy
 * &#064;Author  cxx
 * &#064;Package  com.cxx.entity
 * &#064;Date  2024/5/8 16:21
 * &#064;description: 地道美食
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Delicacy {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String province;
    private String name;
    private String description;
    private String imageUrl;
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
