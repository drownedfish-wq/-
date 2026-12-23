package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.HotelOrder;

import java.util.List;

public interface HotelOrderService extends IService<HotelOrder> {
    // 根据用户ID查询订单列表
    List<HotelOrder> getOrdersByUserId(Long userId);
    
    // 创建订单
    HotelOrder createOrder(HotelOrder order);
    
    // 支付订单
    boolean payOrder(Long orderId);
    
    // 取消订单
    boolean cancelOrder(Long orderId);
}