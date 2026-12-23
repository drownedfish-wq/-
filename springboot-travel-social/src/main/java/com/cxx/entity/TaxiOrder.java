package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 打车订单主表
 */
@Data
@TableName("taxi_order")
public class TaxiOrder {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 业务订单号（可读）
     */
    private String orderNo;
    
    /**
     * 乘客ID，外键->user.id
     */
    private Long userId;
    
    /**
     * 司机ID，外键->driver.id
     */
    private Long driverId;
    
    /**
     * 订单状态：0-待接单 1-已接单 2-已到达 3-行程中 4-已送达 5-已完成 6-已取消
     */
    private Integer status;
    
    /**
     * 起点文字
     */
    private String startAddress;
    
    /**
     * 起点经度
     */
    private BigDecimal startLon;
    
    /**
     * 起点纬度
     */
    private BigDecimal startLat;
    
    /**
     * 终点文字
     */
    private String endAddress;
    
    /**
     * 终点经度
     */
    private BigDecimal endLon;
    
    /**
     * 终点纬度
     */
    private BigDecimal endLat;
    
    /**
     * 预估/最终里程（km）
     */
    private BigDecimal distanceKm;
    
    /**
     * 预估/最终价格（元）
     */
    private BigDecimal price;
    
    /**
     * 支付状态：0-未支付 1-已支付 2-支付失败
     */
    private Integer payStatus;
    
    /**
     * 逻辑删除：0-正常 1-删除
     */
    @TableLogic
    private Integer deleted;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private Date createTime;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}