package com.cxx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.RouteOrder;
import com.cxx.mapper.RouteOrderMapper;
import com.cxx.service.RouteOrderService;
import com.cxx.service.WalletService; // 新增：引入钱包服务
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // 新增：事务注解

import java.util.Date;
import java.util.List;

/**
 * 路线订单业务逻辑实现类
 */
@Service
public class RouteOrderServiceImpl extends ServiceImpl<RouteOrderMapper, RouteOrder> implements RouteOrderService {

    @Autowired // 新增：注入钱包服务（若启动报错，确认WalletService已注入Spring容器）
    private WalletService walletService;

    @Override
    public List<RouteOrder> getOrdersByUserId(Long userId) {
        return baseMapper.selectOrdersByUserId(userId);
    }

    @Override
    public RouteOrder createOrder(RouteOrder order) {
        // 设置默认状态为未支付
        if (order.getStatus() == null) {
            order.setStatus(0);
        }
        // 新增：补充创建时间，提升数据完整性
        if (order.getCreateTime() == null) {
            order.setCreateTime(new Date());
        }
        // 保存订单
        this.save(order);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class) // 新增：事务保证扣款+更新订单原子性
    public boolean payOrder(Long orderId) {
        // 1. 先查询订单（修复原逻辑：未校验订单当前状态的问题）
        RouteOrder order = baseMapper.selectById(orderId);

        // 2. 校验订单：存在且状态为未支付
        if (order == null || order.getStatus() != 0) {
            return false; // 订单不存在/已支付/已取消
        }

        // 3. 核心：调用钱包服务扣款（适配路线订单字段）
        // 若你的金额字段是price，替换为order.getPrice()
        boolean deductSuccess = walletService.payOrderFromWallet(
                order.getUserId(),        // 订单所属用户ID
                order.getPrice(),    // 路线订单金额（BigDecimal类型）
                "route_" + orderId        // 订单ID加前缀，区分路线订单扣款记录
        );

        // 4. 扣款失败，直接返回false（不更新订单状态）
        if (!deductSuccess) {
            return false;
        }

        // 5. 扣款成功，更新订单状态为已支付
        RouteOrder updateOrder = new RouteOrder();
        updateOrder.setId(orderId);
        updateOrder.setStatus(1);
        updateOrder.setUpdateTime(new Date()); // 新增：记录支付时间
        return this.updateById(updateOrder);
    }

    @Override
    public boolean cancelOrder(Long orderId) {
        // 先查询订单，校验状态（修复原逻辑漏洞）
        RouteOrder order = baseMapper.selectById(orderId);
        if (order == null || order.getStatus() != 0) {
            return false;
        }

        // 更新订单状态为已取消
        RouteOrder updateOrder = new RouteOrder();
        updateOrder.setId(orderId);
        updateOrder.setStatus(2);
        updateOrder.setUpdateTime(new Date()); // 新增：记录取消时间
        return this.updateById(updateOrder);
    }
}