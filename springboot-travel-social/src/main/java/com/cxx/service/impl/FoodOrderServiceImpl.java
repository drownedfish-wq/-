package com.cxx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.FoodOrder;
import com.cxx.mapper.FoodOrderMapper;
import com.cxx.service.FoodOrderService;
import com.cxx.service.WalletService; // 新增：引入钱包服务
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // 新增：事务注解

import java.util.Date; // 新增：用于更新时间
import java.util.List;

@Service
public class FoodOrderServiceImpl extends ServiceImpl<FoodOrderMapper, FoodOrder> implements FoodOrderService {

    @Autowired
    private FoodOrderMapper foodOrderMapper;

    @Autowired // 新增：注入钱包服务
    private WalletService walletService;

    @Override
    public List<FoodOrder> getOrdersByUserId(Long userId) {
        return foodOrderMapper.selectOrdersByUserId(userId);
    }

    @Override
    public FoodOrder createOrder(FoodOrder order) {
        order.setStatus(0);
        // 新增：设置创建时间（可选，提升数据完整性）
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
        FoodOrder order = baseMapper.selectById(orderId);

        // 2. 校验订单状态（未支付）
        if (order == null || order.getStatus() != 0) {
            return false; // 订单不存在/已支付/已取消
        }

        // 3. 核心：调用钱包服务扣款（适配美食订单字段）
        boolean deductSuccess = walletService.payOrderFromWallet(
                order.getUserId(),        // 订单所属用户ID
                order.getPrice(),         // 美食订单金额（对应price字段）
                "food_" + orderId        // 订单ID前缀标记，区分美食订单
        );

        // 4. 扣款失败直接返回
        if (!deductSuccess) {
            return false;
        }

        // 5. 扣款成功，更新订单状态为已支付
        order.setStatus(1);
        order.setUpdateTime(new Date()); // 新增：更新订单修改时间
        return baseMapper.updateById(order) > 0;
    }

    @Override
    public boolean cancelOrder(Long orderId) {
        FoodOrder order = baseMapper.selectById(orderId);
        if (order != null && order.getStatus() == 0) {
            order.setStatus(2);
            order.setUpdateTime(new Date()); // 新增：更新取消时间
            return baseMapper.updateById(order) > 0;
        }
        return false;
    }
}