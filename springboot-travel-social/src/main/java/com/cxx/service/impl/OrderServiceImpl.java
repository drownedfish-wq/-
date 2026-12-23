package com.cxx.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.*;
import com.cxx.mapper.*;
import com.cxx.service.OrderService;
import com.cxx.service.WalletService;
import com.cxx.utils.UserHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Orders> implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);

    @Autowired
    private GoodsMapper goodsMapper;
    @Autowired
    private UserInfoMapper userInfoMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private WalletService walletService;

    //获取用户订单（无需修改）
    @Override
    public R getOrderByUserId(Integer status) {
        try {
            Long userId = UserHolder.getUser().getId();
            LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Orders::getUserId, userId);
            queryWrapper.orderByDesc(Orders::getCreateTime);
            if (status != null) {
                queryWrapper.eq(Orders::getStatus, status);
            }
            List<Orders> orders = baseMapper.selectList(queryWrapper);

            // 为每个订单查询对应的订单商品列表
            orders.forEach(order -> {
                LambdaQueryWrapper<OrderItem> itemQueryWrapper = new LambdaQueryWrapper<>();
                itemQueryWrapper.eq(OrderItem::getOrderId, order.getId());
                List<OrderItem> orderItems = orderItemMapper.selectList(itemQueryWrapper);
                order.setOrderItems(orderItems);
            });

            return R.success(orders);
        } catch (Exception e) {
            log.error("获取订单失败: {}", e.getMessage());
            return R.error("请先登录！");
        }
    }

    //用户删除订单（无需修改）
    @Override
    public R deleteOrder(String orderNo) {
        try {
            LambdaQueryWrapper<Orders> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Orders::getOrderNo, orderNo);
            Orders orders = baseMapper.selectOne(queryWrapper);
            if (orders == null) {
                return R.error("订单不存在！");
            }
            baseMapper.delete(queryWrapper); // 删除数据库中的订单信息
            return R.success();
        } catch (Exception e) {
            return R.error("删除订单失败！");
        }
    }

    //用户创建订单（修复字段缺失+事务回滚问题）
    @Override
    @Transactional(rollbackFor = Exception.class) // 明确指定所有异常都回滚
    public R createOrder(Orders orders) {
        try {
            synchronized (OrderServiceImpl.class) {
                Long userId = UserHolder.getUser().getId();

                // 1. 基础校验：订单商品+收货信息
                if (orders.getOrderItems() == null || orders.getOrderItems().isEmpty()) {
                    throw new RuntimeException("订单商品不能为空！"); // 抛异常触发回滚
                }
                // 新增：校验收货信息（必填）
                if (orders.getConsigneeName() == null || orders.getConsigneeName().trim().isEmpty()) {
                    throw new RuntimeException("收货人姓名不能为空！");
                }
                if (orders.getConsigneePhone() == null || orders.getConsigneePhone().trim().isEmpty()) {
                    throw new RuntimeException("收货人手机号不能为空！");
                }
                if (orders.getConsigneeAddress() == null || orders.getConsigneeAddress().trim().isEmpty()) {
                    throw new RuntimeException("收货人地址不能为空！");
                }

                // 2. 检查所有商品库存并计算商品总价（BigDecimal精准计算）
                BigDecimal goodsTotalPrice = BigDecimal.ZERO;
                for (OrderItem orderItem : orders.getOrderItems()) {
                    Goods goods = goodsMapper.selectById(orderItem.getGoodsId());
                    if (goods == null) {
                        throw new RuntimeException("商品不存在！");
                    }
                    if (goods.getStock() < orderItem.getQuantity()) {
                        throw new RuntimeException(goods.getGoodsDesc() + " 库存不足！");
                    }
                    // 计算商品总价
                    BigDecimal itemPrice = BigDecimal.valueOf(orderItem.getPrice());
                    BigDecimal quantity = BigDecimal.valueOf(orderItem.getQuantity());
                    goodsTotalPrice = goodsTotalPrice.add(itemPrice.multiply(quantity));
                }

                // 3. 计算订单总价（运费+商品总价）
                BigDecimal freight = orders.getFreight() != null ?
                        BigDecimal.valueOf(orders.getFreight()) : BigDecimal.ZERO;
                BigDecimal totalPrice = goodsTotalPrice.add(freight);

                // 4. 钱包扣款（核心逻辑）
                String tempBizId = "goods_order_" + System.currentTimeMillis();
                boolean deductSuccess = walletService.payOrderFromWallet(
                        userId,
                        totalPrice,
                        tempBizId
                );
                if (!deductSuccess) {
                    throw new RuntimeException("钱包余额不足或钱包状态异常，订单创建失败！");
                }

                // 5. 生成订单编号
                String orderNo = DateUtil.format(new Date(), "yyyyMMdd") + "-" + System.currentTimeMillis();

                // 6. 设置订单完整信息（包含收货信息）
                orders.setOrderNo(orderNo);
                orders.setUserId(userId);
                orders.setStatus(0); // 待发货
                orders.setTotalPrice(BigDecimal.valueOf(totalPrice.doubleValue())); // 适配double类型
                // 新增：确保收货信息赋值到订单对象
                orders.setCreateTime(new Date());
                orders.setUpdateTime(new Date());

                // 7. 插入订单信息（此时包含所有必填字段）
                baseMapper.insert(orders);

                // 8. 插入订单商品信息并更新商品库存
                for (OrderItem orderItem : orders.getOrderItems()) {
                    orderItem.setOrderId(orders.getId());
                    orderItemMapper.insert(orderItem);

                    // 更新商品库存
                    Goods goods = goodsMapper.selectById(orderItem.getGoodsId());
                    goodsMapper.update(new Goods(), new LambdaUpdateWrapper<Goods>()
                            .set(Goods::getStock, goods.getStock() - orderItem.getQuantity())
                            .eq(Goods::getId, orderItem.getGoodsId()));
                }

                return R.success("订单创建成功！已扣减钱包余额¥" + totalPrice);
            }
        } catch (Exception e) {
            log.error("创建订单失败: {}", e.getMessage(), e); // 打印完整异常栈
            // 抛出异常触发事务回滚（关键！）
            throw new RuntimeException("订单创建失败：" + e.getMessage());
        }
    }
}