package com.cxx.controller;

import com.cxx.entity.Orders;
import com.cxx.entity.R;
import com.cxx.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 根据用户ID获取订单列表
     */
    @GetMapping("/getOrderByUserId")
    public R getOrderByUserId(@RequestParam Long userId, @RequestParam(required = false) Integer status) {
        List<Orders> orders;
        if (status != null) {
            orders = orderService.getOrdersByUserIdAndStatus(userId, status);
        } else {
            orders = orderService.getOrdersByUserId(userId);
        }
        return R.success(orders);
    }

    /**
     * 创建订单
     */
    @PostMapping("/create")
    public R createOrder(@RequestBody Orders order) {
        try {
            boolean result = orderService.createOrder(order);
            if (result) {
                return R.success("订单创建成功");
            } else {
                return R.error("订单创建失败");
            }
        } catch (Exception e) {
            return R.error("订单创建异常: " + e.getMessage());
        }
    }

    /**
     * 更新订单状态
     */
    @PutMapping("/updateOrderStatus/{orderId}")
    public R updateOrderStatus(@PathVariable Long orderId) {
        try {
            boolean result = orderService.updateOrderStatus(orderId);
            if (result) {
                return R.success("订单状态更新成功");
            } else {
                return R.error("订单状态更新失败");
            }
        } catch (Exception e) {
            return R.error("订单状态更新异常: " + e.getMessage());
        }
    }

    /**
     * 删除订单
     */
    @DeleteMapping("/deleteOrder/{orderNo}")
    public R deleteOrder(@PathVariable String orderNo) {
        try {
            boolean result = orderService.deleteOrder(orderNo);
            if (result) {
                return R.success("订单删除成功");
            } else {
                return R.error("订单删除失败");
            }
        } catch (Exception e) {
            return R.error("订单删除异常: " + e.getMessage());
        }
    }
}