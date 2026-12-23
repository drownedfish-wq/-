package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.util.Date;
/**
 * &#064;Title:  FaceAuthentication
 * &#064;Author  cxx
 * &#064;Package  com.cxx.entity
 * &#064;Date  2024/4/2 13:05
 * &#064;description: 实名认证
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RealNameAuthentication implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;//用户id
    private String faceImage;//人脸图片
    private String name;//姓名
    private String code;//身份证号
    private String nation;//民族
    private String cardImage;//身份证图片
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
