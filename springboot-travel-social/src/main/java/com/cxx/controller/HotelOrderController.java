package com.cxx.controller;

import com.cxx.entity.HotelOrder;
import com.cxx.entity.R;
import com.cxx.mapper.HotelMapper;
import com.cxx.service.HotelOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/hotelOrder")
@Api("酒店订单服务")
public class HotelOrderController {

    @Autowired
    private HotelOrderService hotelOrderService;

    @Autowired
    private HotelMapper hotelMapper;

    /**
     * 根据用户ID获取订单列表
     */
    @GetMapping("/getOrdersByUserId")
    @ApiOperation(value = "根据用户ID获取订单列表", response = HotelOrder.class)
    public R getOrdersByUserId(@RequestParam("userId") Long userId) {
        try {
            if (userId == null) {
                return R.error("用户ID不能为空");
            }
            List<HotelOrder> orders = hotelOrderService.getOrdersByUserId(userId);
            return R.success(orders);
        } catch (Exception e) {
            return R.error("查询酒店订单失败：" + e.getMessage());
        }
    }

    @PostMapping("/createOrder")
    @ApiOperation(value = "创建订单", response = HotelOrder.class)
    public R createOrder(@RequestBody HotelOrder order) {
        try {
            // 基础参数校验
            if (order.getUserId() == null || order.getHotelId() == null) {
                return R.error("用户ID和酒店ID不能为空");
            }
            if (order.getTotalPrice() == null || order.getTotalPrice().compareTo(BigDecimal.valueOf(0)) <= 0) {
                return R.error("订单金额必须大于0");
            }

            order.setStatus(0);
            HotelOrder createdOrder = hotelOrderService.createOrder(order);
            return R.success(createdOrder);
        } catch (Exception e) {
            return R.error("创建酒店订单失败：" + e.getMessage());
        }
    }

    @PostMapping("/payOrder")
    @ApiOperation(value = "支付订单")
    public R payOrder(@RequestBody HotelOrder order) {
        try {
            if (order.getId() == null) {
                return R.error("订单ID不能为空");
            }

            boolean success = hotelOrderService.payOrder(order.getId());
            if (success) {
                return R.success("酒店订单支付成功");
            } else {
                // 精准提示失败原因
                return R.error("支付失败（余额不足/钱包禁用/订单状态已变更）");
            }
        } catch (Exception e) {
            return R.error("酒店订单支付异常：" + e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancelOrder")
    @ApiOperation(value = "取消订单")
    public R cancelOrder(@RequestBody HotelOrder order) {
        try {
            if (order.getId() == null) {
                return R.error("订单ID不能为空");
            }

            boolean success = hotelOrderService.cancelOrder(order.getId());
            if (success) {
                return R.success("酒店订单取消成功");
            } else {
                return R.error("取消失败，订单状态可能已变更");
            }
        } catch (Exception e) {
            return R.error("取消酒店订单异常：" + e.getMessage());
        }
    }
}