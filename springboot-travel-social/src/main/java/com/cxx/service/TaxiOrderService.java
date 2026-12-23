package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.dto.TaxiOrderCreateDTO;
import com.cxx.entity.TaxiOrder;
import com.cxx.vo.TaxiOrderVO;

import java.util.List;

/**
 * 打车订单服务
 */
public interface TaxiOrderService extends IService<TaxiOrder> {
    /**
     * 创建打车订单
     */
    TaxiOrder createOrder(Long userId, TaxiOrderCreateDTO dto);
    
    /**
     * 获取用户的订单列表
     */
    List<TaxiOrderVO> getOrdersByUserId(Long userId);
    
    /**
     * 获取订单详情
     */
    TaxiOrderVO getOrderById(Long id);
    
    /**
     * 取消订单
     */
    boolean cancelOrder(Long id, Long userId);
    
    /**
     * 删除订单（逻辑删除）
     */
    boolean deleteOrder(Long id, Long userId);
    
    /**
     * 更新订单状态
     */
    boolean updateOrderStatus(Long id, Integer status);
    
    /**
     * 确认到达
     */
    boolean confirmArrival(Long id, Long userId);
}