package com.cxx.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 打车订单VO
 */
@Data
public class TaxiOrderVO {
    /**
     * 订单ID
     */
    private Long id;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 业务订单号
     */
    private String orderNo;
    
    /**
     * 起点文字
     */
    private String startAddress;
    
    /**
     * 终点文字
     */
    private String endAddress;
    
    /**
     * 预估/最终里程（km）
     */
    private BigDecimal distanceKm;
    
    /**
     * 预估/最终价格（元）
     */
    private BigDecimal price;
    
    /**
     * 订单状态：0-待接单 1-已接单 2-已到达 3-行程中 4-已送达 5-已完成 6-已取消
     */
    private Integer status;
    
    /**
     * 支付状态：0-未支付 1-已支付 2-支付失败
     */
    private Integer payStatus;
    
    /**
     * 司机姓名
     */
    private String driverName;
    
    /**
     * 车牌号
     */
    private String carNumber;
    
    /**
     * 车型
     */
    private String carType;
    
    /**
     * 创建时间
     */
    private Date createTime;
}