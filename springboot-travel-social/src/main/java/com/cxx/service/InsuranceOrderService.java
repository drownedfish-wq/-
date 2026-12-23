package com.cxx.service;

import com.cxx.entity.InsuranceOrder;

import java.util.Date;
import java.util.List;

/**
 * 保险订单服务接口
 */
public interface InsuranceOrderService {
    /**
     * 创建保险订单
     */
    InsuranceOrder createInsuranceOrder(Long userId, Long insuranceId, Date startTime, Date endTime);
    
    /**
     * 根据用户ID获取保险订单列表
     */
    List<InsuranceOrder> getInsuranceOrdersByUserId(Long userId);
    
    /**
     * 根据订单ID获取保险订单详情
     */
    InsuranceOrder getInsuranceOrderById(Long id);
    
    /**
     * 更新保险订单状态
     */
    boolean updateInsuranceOrderStatus(Long id, Integer status);
    
    /**
     * 根据保险ID获取订单列表
     */
    List<InsuranceOrder> getInsuranceOrdersByInsuranceId(Long insuranceId);
}