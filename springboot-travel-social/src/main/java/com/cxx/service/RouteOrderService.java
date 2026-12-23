package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.RouteOrder;

import java.util.List;

public interface RouteOrderService extends IService<RouteOrder> {
    // 根据用户ID查询订单列表
    List<RouteOrder> getOrdersByUserId(Long userId);
    
    // 创建订单
    RouteOrder createOrder(RouteOrder order);
    
    // 支付订单
    boolean payOrder(Long orderId);
    
    // 取消订单
    boolean cancelOrder(Long orderId);
}