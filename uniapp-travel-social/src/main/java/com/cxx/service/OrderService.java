package com.cxx.service;

import com.cxx.entity.Orders;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface OrderService extends IService<Orders> {
    
    /**
     * 根据用户ID获取订单列表
     */
    List<Orders> getOrdersByUserId(Long userId);
    
    /**
     * 根据用户ID和订单状态获取订单列表
     */
    List<Orders> getOrdersByUserIdAndStatus(Long userId, Integer status);
    
    /**
     * 创建订单
     */
    boolean createOrder(Orders order);
    
    /**
     * 更新订单状态
     */
    boolean updateOrderStatus(Long orderId);
    
    /**
     * 删除订单
     */
    boolean deleteOrder(String orderNo);
}