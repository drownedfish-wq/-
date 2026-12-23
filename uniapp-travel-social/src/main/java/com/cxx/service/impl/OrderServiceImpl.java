package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.Orders;
import com.cxx.mapper.OrderMapper;
import com.cxx.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Orders> implements OrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Override
    public List<Orders> getOrdersByUserId(Long userId) {
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Orders::getUserId, userId);
        queryWrapper.orderByDesc(Orders::getCreateTime); // 按创建时间倒序
        return orderMapper.selectList(queryWrapper);
    }

    @Override
    public List<Orders> getOrdersByUserIdAndStatus(Long userId, Integer status) {
        LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Orders::getUserId, userId);
        queryWrapper.eq(Orders::getStatus, status);
        queryWrapper.orderByDesc(Orders::getCreateTime);
        return orderMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional
    public boolean createOrder(Orders order) {
        // 设置默认订单号如果为空
        if (order.getOrderNo() == null || order.getOrderNo().isEmpty()) {
            String orderNo = "ORD" + System.currentTimeMillis() + (int)(Math.random() * 1000);
            order.setOrderNo(orderNo);
        }
        
        // 设置默认状态为待发货（0）
        if (order.getStatus() == null) {
            order.setStatus(0);
        }
        
        // 保存订单
        int result = orderMapper.insert(order);
        return result > 0;
    }

    @Override
    @Transactional
    public