package com.cxx.controller;

import com.cxx.entity.RouteOrder;
import com.cxx.entity.R;
import com.cxx.service.RouteOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/routeOrder")
@Api("路线订单服务")
public class RouteOrderController {

    @Autowired
    private RouteOrderService routeOrderService;

    /**
     * 根据用户ID获取订单列表
     */
    @GetMapping("/getOrdersByUserId")
    @ApiOperation(value = "根据用户ID获取订单列表", response = RouteOrder.class)
    public R getOrdersByUserId(@RequestParam("userId") Long userId) {
        try {
            // 新增：参数非空校验
            if (userId == null) {
                return R.error("用户ID不能为空");
            }
            List<RouteOrder> orders = routeOrderService.getOrdersByUserId(userId);
            return R.success(orders);
        } catch (Exception e) {
            // 新增：全局异常捕获
            return R.error("查询路线订单失败：" + e.getMessage());
        }
    }

    /**
     * 创建订单
     */
    @PostMapping("/createOrder")
    @ApiOperation(value = "创建订单", response = RouteOrder.class)
    public R createOrder(@RequestBody RouteOrder order) {
        try {
            // 新增：核心参数校验
            if (order.getUserId() == null) {
                return R.error("用户ID不能为空");
            }
            if (order.getPrice() == null || order.getPrice().compareTo(BigDecimal.valueOf(0)) <= 0) {
                return R.error("订单金额必须大于0");
            }

            // 补充创建时间
            order.setCreateTime(new Date());
            RouteOrder createdOrder = routeOrderService.createOrder(order);
            return R.success(createdOrder);
        } catch (Exception e) {
            return R.error("创建路线订单失败：" + e.getMessage());
        }
    }

    /**
     * 支付订单
     */
    @PostMapping("/payOrder")
    @ApiOperation(value = "支付订单")
    public R payOrder(@RequestBody RouteOrder order) {
        try {
            // 新增：订单ID非空校验
            if (order.getId() == null) {
                return R.error("订单ID不能为空");
            }

            boolean success = routeOrderService.payOrder(order.getId());
            if (success) {
                return R.success("路线订单支付成功");
            } else {
                // 新增：精准提示失败原因
                return R.error("支付失败（余额不足/钱包禁用/订单状态已变更）");
            }
        } catch (Exception e) {
            return R.error("路线订单支付异常：" + e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancelOrder")
    @ApiOperation(value = "取消订单")
    public R cancelOrder(@RequestBody RouteOrder order) {
        try {
            // 新增：订单ID非空校验
            if (order.getId() == null) {
                return R.error("订单ID不能为空");
            }

            boolean success = routeOrderService.cancelOrder(order.getId());
            if (success) {
                return R.success("路线订单取消成功");
            } else {
                return R.error("取消失败，订单状态可能已变更");
            }
        } catch (Exception e) {
            return R.error("取消路线订单异常：" + e.getMessage());
        }
    }
}