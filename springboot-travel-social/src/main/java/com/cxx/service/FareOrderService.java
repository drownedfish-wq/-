package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.FareOrder;

import java.util.List;

public interface FareOrderService extends IService<FareOrder> {
    // 根据用户ID查询订单列表
    List<FareOrder> getOrdersByUserId(Long userId);
    
    // 创建订单
    FareOrder createOrder(FareOrder order);
    
    // 支付订单
    boolean payOrder(Long orderId);
    
    // 取消订单
    boolean cancelOrder(Long orderId);
}