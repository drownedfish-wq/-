package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.FoodOrder;

import java.util.List;

public interface FoodOrderService extends IService<FoodOrder> {
    // 根据用户ID查询订单列表
    List<FoodOrder> getOrdersByUserId(Long userId);
    
    // 创建订单
    FoodOrder createOrder(FoodOrder order);
    
    // 支付订单
    boolean payOrder(Long orderId);
    
    // 取消订单
    boolean cancelOrder(Long orderId);
}