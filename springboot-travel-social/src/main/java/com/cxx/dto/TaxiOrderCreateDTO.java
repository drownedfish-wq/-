
package com.cxx.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 打车订单创建DTO
 */
@Data
public class TaxiOrderCreateDTO {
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
     * 预估里程（km）
     */
    private BigDecimal distanceKm;
    
    /**
     * 预估价格（元）
     */
    private BigDecimal price;
}
