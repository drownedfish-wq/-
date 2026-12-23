package com.cxx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.FareOrder;
import com.cxx.mapper.FareOrderMapper;
import com.cxx.service.FareOrderService;
import com.cxx.service.WalletService; // 新增
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // 新增

import java.util.Date; // 新增
import java.util.List;

@Service
public class FareOrderServiceImpl extends ServiceImpl<FareOrderMapper, FareOrder> implements FareOrderService {

    @Autowired
    private FareOrderMapper fareOrderMapper;

    @Autowired // 新增：注入钱包服务
    private WalletService walletService;

    @Override
    public List<FareOrder> getOrdersByUserId(Long userId) {
        return fareOrderMapper.selectOrdersByUserId(userId);
    }

    @Override
    public FareOrder createOrder(FareOrder order) {
        order.setStatus(0);
        // 新增：设置订单创建时间
        if (order.getCreateTime() == null) {
            order.setCreateTime(new Date());
        }
        baseMapper.insert(order);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 新增：事务保证原子性
    public boolean payOrder(Long orderId) {
        // 1. 查询订单
        FareOrder order = baseMapper.selectById(orderId);

        // 2. 校验订单状态
        if (order == null || order.getStatus() != 0) {
            return false;
        }

        // 3. 调用钱包扣款（核心改动）
        boolean deductSuccess = walletService.payOrderFromWallet(
                order.getUserId(),    // 订单所属用户ID
                order.getPrice(),     // 订单金额（对应FareOrder的price字段）
                "fare_" + orderId       // 订单ID作为业务ID
        );

        // 4. 扣款失败直接返回
        if (!deductSuccess) {
            return false;
        }

        // 5. 扣款成功，更新订单状态
        order.setStatus(1);
        order.setUpdateTime(new Date()); // 新增：更新时间
        return baseMapper.updateById(order) > 0;
    }

    @Override
    public boolean cancelOrder(Long orderId) {
        FareOrder order = baseMapper.selectById(orderId);
        if (order != null && order.getStatus() == 0) {
            order.setStatus(2);
            order.setUpdateTime(new Date()); // 新增：更新时间
            return baseMapper.updateById(order) > 0;
        }
        return false;
    }
}