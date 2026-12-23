package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * &#064;Title:  Address
 * &#064;Author  cxx
 * &#064;Package  com.cxx.entity
 * &#064;Date  2024/5/11 12:11
 * &#064;description:用户收货地址
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Address {
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    private Long userId;//用户id
    private String name;//收货人
    private String phone;//手机号
    private String region;//地区
    private String detail;//详细地址
    private Boolean isDefault;//是否默认
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
}
