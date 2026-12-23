package com.cxx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.HotelOrder;
import com.cxx.mapper.HotelOrderMapper;
import com.cxx.service.HotelOrderService;
import com.cxx.service.WalletService; // 新增：引入钱包服务
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // 新增：事务注解

import java.util.List;

@Service
public class HotelOrderServiceImpl extends ServiceImpl<HotelOrderMapper, HotelOrder> implements HotelOrderService {

    @Autowired
    private HotelOrderMapper hotelOrderMapper;

    @Autowired // 新增：注入钱包服务
    private WalletService walletService;

    @Override
    public List<HotelOrder> getOrdersByUserId(Long userId) {
        return hotelOrderMapper.selectOrdersByUserId(userId);
    }

    @Override
    public HotelOrder createOrder(HotelOrder order) {
        // 保存订单（状态已在控制层设置）
        hotelOrderMapper.insertHotelOrder(order);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 新增：事务保证原子性（扣款+更新订单）
    public boolean payOrder(Long orderId) {
        // 1. 查询订单
        HotelOrder order = hotelOrderMapper.selectOrderById(orderId);

        // 2. 校验订单状态（未支付）
        if (order == null || order.getStatus() != 0) {
            return false; // 订单不存在/已支付/已取消
        }

        // 3. 核心：调用钱包服务扣款（适配酒店订单字段）
        boolean deductSuccess = walletService.payOrderFromWallet(
                order.getUserId(),        // 订单所属用户ID
                order.getTotalPrice(),    // 酒店订单总金额（对应totalPrice字段）
                "hotel_" + orderId        // 订单ID前缀标记（区分酒店/车票订单，方便对账）
        );

        // 4. 扣款失败直接返回
        if (!deductSuccess) {
            return false;
        }

        // 5. 扣款成功，更新订单状态为已支付
        int updateResult = hotelOrderMapper.updateOrderStatus(orderId, 1);
        return updateResult > 0;
    }

    @Override
    public boolean cancelOrder(Long orderId) {
        // 使用自定义方法根据订单ID查询订单
        HotelOrder order = hotelOrderMapper.selectOrderById(orderId);

        // 检查订单是否存在且状态为未支付
        if (order != null && order.getStatus() == 0) {
            // 使用自定义方法更新订单状态为已取消
            int updateResult = hotelOrderMapper.updateOrderStatus(orderId, 2);
            // 返回更新结果
            return updateResult > 0;
        }

        // 订单不存在或状态不符合要求，返回false
        return false;
    }
}