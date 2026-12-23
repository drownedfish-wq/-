package com.cxx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.dto.TaxiOrderCreateDTO;
import com.cxx.entity.TaxiOrder;
import com.cxx.mapper.TaxiOrderMapper;
import com.cxx.service.DriverService;
import com.cxx.service.TaxiOrderService;
import com.cxx.service.WalletService;
import com.cxx.utils.OrderNoUtils;
import com.cxx.vo.TaxiOrderVO;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;

/**
 * 打车订单服务实现
 */
@Service
public class TaxiOrderServiceImpl extends ServiceImpl<TaxiOrderMapper, TaxiOrder> implements TaxiOrderService {
    
    @Resource
    private DriverService driverService;
    
    @Resource
    private WalletService walletService;
    
    @Override
    public TaxiOrder createOrder(Long userId, TaxiOrderCreateDTO dto) {
        // 创建订单
        TaxiOrder taxiOrder = new TaxiOrder();
        taxiOrder.setOrderNo(OrderNoUtils.generateTaxiOrderNo());
        taxiOrder.setUserId(userId);
        taxiOrder.setStartAddress(dto.getStartAddress());
        taxiOrder.setStartLon(dto.getStartLon());
        taxiOrder.setStartLat(dto.getStartLat());
        taxiOrder.setEndAddress(dto.getEndAddress());
        taxiOrder.setEndLon(dto.getEndLon());
        taxiOrder.setEndLat(dto.getEndLat());
        taxiOrder.setDistanceKm(dto.getDistanceKm());
        taxiOrder.setPrice(dto.getPrice());
        taxiOrder.setStatus(0); // 0-待接单
        taxiOrder.setPayStatus(0); // 0-未支付
        
        // 保存订单
        save(taxiOrder);
        
        // 异步模拟完整订单流程
        new Thread(() -> {
            try {
                // 模拟延迟2秒后接单
                Thread.sleep(2000);
                // 随机分配司机
                com.cxx.entity.Driver driver = driverService.assignDriver();
                if (driver != null) {
                    // 更新订单状态为已接单
                        TaxiOrder updatedOrder = getById(taxiOrder.getId());
                        if (updatedOrder != null && updatedOrder.getStatus() == 0) {
                            updatedOrder.setDriverId(driver.getId());
                            updatedOrder.setStatus(1); // 1-已接单
                            updateById(updatedOrder);
                            System.out.println("订单" + taxiOrder.getId() + "状态更新为1-已接单");
                            
                            // 模拟延迟3秒后司机到达
                            Thread.sleep(3000);
                            updatedOrder = getById(taxiOrder.getId());
                            if (updatedOrder != null && updatedOrder.getStatus() == 1) {
                                updatedOrder.setStatus(2); // 2-已到达
                                updateById(updatedOrder);
                                System.out.println("订单" + taxiOrder.getId() + "状态更新为2-已到达");
                                
                                // 模拟延迟2秒后开始行程
                                Thread.sleep(2000);
                                updatedOrder = getById(taxiOrder.getId());
                                if (updatedOrder != null && updatedOrder.getStatus() == 2) {
                                    updatedOrder.setStatus(3); // 3-行程中
                                    updateById(updatedOrder);
                                    System.out.println("订单" + taxiOrder.getId() + "状态更新为3-行程中");
                                    
                                    // 模拟延迟5秒后到达目的地
                                    Thread.sleep(5000);
                                    updatedOrder = getById(taxiOrder.getId());
                                    if (updatedOrder != null && updatedOrder.getStatus() == 3) {
                                        updatedOrder.setStatus(4); // 4-已送达
                                        updateById(updatedOrder);
                                        System.out.println("订单" + taxiOrder.getId() + "状态更新为4-已送达");
                                        
                                        // 模拟延迟2秒后订单完成
                                        Thread.sleep(2000);
                                        updatedOrder = getById(taxiOrder.getId());
                                        if (updatedOrder != null && updatedOrder.getStatus() == 4) {
                                            // 使用钱包支付打车费用
                                            String bizId = "taxi_" + updatedOrder.getId();
                                            boolean paySuccess = walletService.payOrderFromWallet(
                                                    updatedOrder.getUserId(),
                                                    updatedOrder.getPrice(),
                                                    bizId
                                            );
                                            
                                            if (paySuccess) {
                                                updatedOrder.setStatus(5); // 5-已完成
                                                updatedOrder.setPayStatus(1); // 1-已支付
                                                updateById(updatedOrder);
                                                System.out.println("订单" + taxiOrder.getId() + "状态更新为5-已完成，支付成功");
                                            } else {
                                                updatedOrder.setPayStatus(2); // 2-支付失败
                                                updateById(updatedOrder);
                                                System.out.println("订单" + taxiOrder.getId() + "支付失败：钱包余额不足或钱包状态异常");
                                                // 支付失败时可以设置为特殊状态，这里暂时保持已送达状态
                                            }
                                        } else if (updatedOrder != null && updatedOrder.getStatus() == 6) {
                                            System.out.println("订单" + taxiOrder.getId() + "已被取消，停止模拟流程");
                                            return;
                                        }
                                    } else if (updatedOrder != null && updatedOrder.getStatus() == 6) {
                                        System.out.println("订单" + taxiOrder.getId() + "已被取消，停止模拟流程");
                                        return;
                                    }
                                } else if (updatedOrder != null && updatedOrder.getStatus() == 6) {
                                    System.out.println("订单" + taxiOrder.getId() + "已被取消，停止模拟流程");
                                    return;
                                }
                            } else if (updatedOrder != null && updatedOrder.getStatus() == 6) {
                                System.out.println("订单" + taxiOrder.getId() + "已被取消，停止模拟流程");
                                return;
                            }
                        } else if (updatedOrder != null && updatedOrder.getStatus() == 6) {
                            System.out.println("订单" + taxiOrder.getId() + "已被取消，停止模拟流程");
                            return;
                        }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        
        return taxiOrder;
    }
    
    @Override
    public List<TaxiOrderVO> getOrdersByUserId(Long userId) {
        return baseMapper.getOrdersByUserId(userId);
    }
    
    @Override
    public TaxiOrderVO getOrderById(Long id) {
        return baseMapper.getOrderById(id);
    }
    
    @Override
    public boolean cancelOrder(Long id, Long userId) {
        TaxiOrder taxiOrder = getById(id);
        if (taxiOrder == null) {
            return false;
        }
        // 验证订单所属权
        if (!taxiOrder.getUserId().equals(userId)) {
            return false;
        }
        // 只有待接单、已接单、已到达状态可以取消
        if (taxiOrder.getStatus() != 0 && taxiOrder.getStatus() != 1 && taxiOrder.getStatus() != 2) {
            return false;
        }
        taxiOrder.setStatus(6); // 6-已取消
        taxiOrder.setPayStatus(0); // 0-未支付（取消订单后无需支付）
        return updateById(taxiOrder);
    }
    
    @Override
    public boolean deleteOrder(Long id, Long userId) {
        TaxiOrder taxiOrder = getById(id);
        if (taxiOrder == null) {
            return false;
        }
        // 验证订单所属权
        if (!taxiOrder.getUserId().equals(userId)) {
            return false;
        }
        return removeById(id);
    }
    
    @Override
    public boolean updateOrderStatus(Long id, Integer status) {
        TaxiOrder taxiOrder = getById(id);
        if (taxiOrder == null) {
            return false;
        }
        taxiOrder.setStatus(status);
        return updateById(taxiOrder);
    }
    
    @Override
    public boolean confirmArrival(Long id, Long userId) {
        TaxiOrder taxiOrder = getById(id);
        if (taxiOrder == null) {
            return false;
        }
        // 验证订单所属权
        if (!taxiOrder.getUserId().equals(userId)) {
            return false;
        }
        // 已接单状态可以确认到达
        if (taxiOrder.getStatus() == 1) {
            taxiOrder.setStatus(2); // 2-已到达
            boolean result = updateById(taxiOrder);
            System.out.println("订单" + id + "状态从1更新为2，结果：" + result);
            return result;
        }
        // 已到达状态可以开始行程
        if (taxiOrder.getStatus() == 2) {
            taxiOrder.setStatus(3); // 3-行程中
            boolean result = updateById(taxiOrder);
            System.out.println("订单" + id + "状态从2更新为3，结果：" + result);
            return result;
        }
        // 行程中状态可以确认送达
        if (taxiOrder.getStatus() == 3) {
            taxiOrder.setStatus(4); // 4-已送达
            boolean result = updateById(taxiOrder);
            System.out.println("订单" + id + "状态从3更新为4，结果：" + result);
            return result;
        }
        // 已送达状态可以确认完成
        if (taxiOrder.getStatus() == 4) {
            taxiOrder.setStatus(5); // 5-已完成
            boolean result = updateById(taxiOrder);
            System.out.println("订单" + id + "状态从4更新为5，结果：" + result);
            return result;
        }
        System.out.println("订单" + id + "当前状态" + taxiOrder.getStatus() + "，无法更新");
        return false;
    }
}