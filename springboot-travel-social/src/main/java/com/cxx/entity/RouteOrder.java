package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("路线订单实体类")
@TableName("route_order")
public class RouteOrder {
    @TableId(type = IdType.AUTO)
    private Long id;                // 订单ID
    private Long userId;            // 用户ID
    private Long routeId;           // 路线ID
    private String routeTitle;      // 路线标题
    private String routeImage;      // 路线图片
    private String destination;     // 目的地
    private Integer days;           // 天数
    private Integer nights;         // 晚数
    private BigDecimal price;       // 订单价格
    private Integer status;         // 订单状态（0=未支付，1=已支付，2=已取消）
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;        // 创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;        // 更新时间
}