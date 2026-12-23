package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 代驾订单实体类
 */
@Data
@TableName("designated_order")
public class DesignatedOrder implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long driverId;

    private String startLocation;

    private String endLocation;

    private BigDecimal startLng;

    private BigDecimal startLat;

    private BigDecimal endLng;

    private BigDecimal endLat;

    private BigDecimal distance;

    private BigDecimal price;

    private Integer status;

    private Date orderTime;

    private Date acceptTime;

    private Date startServiceTime;

    private Date endServiceTime;

    private Date paymentTime;

    private Integer rating;

    private String comment;

    private Date createTime;

    private Date updateTime;
}