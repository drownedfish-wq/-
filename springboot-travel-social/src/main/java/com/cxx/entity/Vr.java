package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * &#064;Title:  Vr
 * &#064;Author  cxx
 * &#064;Package  com.cxx.entity
 * &#064;Date  2024/3/9 11:41
 * &#064;description:vr推荐专区
 */
@Data
public class Vr {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String title;
    private String image;
    private String path;
    private String avatar;
    private String author;
    private String location;
    private Boolean hot;//是否推荐
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
}
