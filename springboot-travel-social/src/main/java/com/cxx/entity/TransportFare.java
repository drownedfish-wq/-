package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("transport_fare")
public class TransportFare {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String city;
    private String origin;
    private String type;
    private BigDecimal priceMin;
    private BigDecimal priceMax;
    private String duration;
    private String remark;
    private Date updateTime;
}
