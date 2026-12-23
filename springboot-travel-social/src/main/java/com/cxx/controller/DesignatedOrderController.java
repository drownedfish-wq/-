package com.cxx.controller;

import com.cxx.entity.DesignatedOrder;
import com.cxx.entity.R;
import com.cxx.service.DesignatedOrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 代驾订单控制器
 */
@RestController
@RequestMapping("/designated-order")
@Slf4j
public class DesignatedOrderController {
    @Resource
    private DesignatedOrderService designatedOrderService;

    /**
     * 创建代驾订单
     */
    @PostMapping
    public R createOrder(@RequestBody DesignatedOrder order) {
        log.info("创建代驾订单: {}", order);
        order.setOrderTime(new Date());
        order.setStatus(0); // 待接单状态
        boolean success = designatedOrderService.save(order);
        return success ? R.success("下单成功") : R.error("下单失败");
    }

    /**
     * 更新订单状态
     */
    @PutMapping("/status/{id}/{status}")
    public R updateOrderStatus(@PathVariable Long id, @PathVariable Integer status) {
        log.info("更新订单状态: {} -> {}", id, status);
        DesignatedOrder order = designatedOrderService.getById(id);
        if (order == null) {
            return R.error("订单不存在");
        }
        order.setStatus(status);
        // 根据状态更新相应的时间
        switch (status) {
            case 1: // 已接单
                order.setAcceptTime(new Date());
                break;
            case 2: // 服务中
                order.setStartServiceTime(new Date());
                break;
            case 3: // 已完成
                order.setEndServiceTime(new Date());
                order.setPaymentTime(new Date());
                break;
        }
        boolean success = designatedOrderService.updateById(order);
        return success ? R.success("状态更新成功") : R.error("状态更新失败");
    }

    /**
     * 司机接单
     */
    @PutMapping("/accept/{orderId}/{driverId}")
    public R acceptOrder(@PathVariable Long orderId, @PathVariable Long driverId) {
        log.info("司机接单: 订单ID={}, 司机ID={}", orderId, driverId);
        DesignatedOrder order = designatedOrderService.getById(orderId);
        if (order == null) {
            return R.error("订单不存在");
        }
        if (order.getStatus() != 0) {
            return R.error("订单已被接单");
        }
        order.setDriverId(driverId);
        order.setStatus(1); // 已接单
        order.setAcceptTime(new Date());
        boolean success = designatedOrderService.updateById(order);
        return success ? R.success("接单成功") : R.error("接单失败");
    }

    /**
     * 根据用户ID获取订单列表
     */
    @GetMapping("/user/{userId}")
    public R getOrdersByUserId(@PathVariable Long userId) {
        log.info("获取用户订单列表: {}", userId);
        // 这里可以根据实际需求添加查询条件，比如按时间排序等
        return R.success(designatedOrderService.list(null));
    }

    /**
     * 根据司机ID获取订单列表
     */
    @GetMapping("/driver/{driverId}")
    public R getOrdersByDriverId(@PathVariable Long driverId) {
        log.info("获取司机订单列表: {}", driverId);
        // 这里可以根据实际需求添加查询条件，比如按时间排序等
        return R.success(designatedOrderService.list(null));
    }

    /**
     * 根据ID获取订单详情
     */
    @GetMapping("/{id}")
    public R getOrderById(@PathVariable Long id) {
        log.info("获取订单详情: {}", id);
        DesignatedOrder order = designatedOrderService.getById(id);
        return R.success(order);
    }
}