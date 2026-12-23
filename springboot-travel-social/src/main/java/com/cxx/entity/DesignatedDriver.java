package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 代驾司机实体类
 */
@Data
@TableName("designated_driver")
public class DesignatedDriver implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String name;

    private String phone;

    private String idCard;

    private String driverLicense;

    private String vehicleModel;

    private String vehiclePlate;

    private Integer status;

    private BigDecimal rating;

    private Date createTime;

    private Date updateTime;
}