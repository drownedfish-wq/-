package com.cxx.controller;

import com.cxx.entity.Fare;
import com.cxx.entity.FareOrder;
import com.cxx.entity.R;
import com.cxx.mapper.FareMapper;
import com.cxx.service.FareOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/fareOrder")
@Api("车票订单服务")
public class FareOrderController {

    @Autowired
    private FareOrderService fareOrderService;

    @Autowired
    private FareMapper fareMapper;

    @GetMapping("/getOrdersByUserId")
    @ApiOperation(value = "根据用户ID获取订单列表", response = FareOrder.class)
    public R getOrdersByUserId(@RequestParam("userId") Long userId) {
        try {
            List<FareOrder> orders = fareOrderService.getOrdersByUserId(userId);
            return R.success(orders);
        } catch (Exception e) {
            return R.error("查询订单失败：" + e.getMessage());
        }
    }

    @PostMapping("/createOrder")
    @ApiOperation(value = "创建订单", response = FareOrder.class)
    public R createOrder(@RequestBody FareOrder order) {
        try {
            if (order.getFareId() == null || order.getUserId() == null) {
                return R.error("车票ID和用户ID不能为空");
            }

            Fare fare = fareMapper.selectById(order.getFareId());
            if (fare != null) {
                order.setDepartureCity(fare.getDepartureCity());
                order.setArrivalCity(fare.getArrivalCity());
                order.setTrainNumber(fare.getTrainNumber());
                order.setDepartureTime(fare.getDepartureTime());
                order.setArrivalTime(fare.getArrivalTime());
                order.setPrice(fare.getPrice());
                order.setSeatType(fare.getSeatType());
                order.setRemainingSeats(fare.getRemainingSeats());
                order.setFareType(fare.getFareType());
            } else {
                return R.error("车票信息不存在");
            }

            // 新增：设置创建时间
            order.setCreateTime(new Date());
            FareOrder createdOrder = fareOrderService.createOrder(order);
            return R.success(createdOrder);
        } catch (Exception e) {
            return R.error("创建订单失败：" + e.getMessage());
        }
    }

    @PostMapping("/payOrder")
    @ApiOperation(value = "支付订单")
    public R payOrder(@RequestBody FareOrder order) {
        try {
            if (order.getId() == null) {
                return R.error("订单ID不能为空");
            }

            boolean success = fareOrderService.payOrder(order.getId());
            if (success) {
                return R.success("支付成功");
            } else {
                // 优化提示：区分不同失败原因
                return R.error("支付失败（余额不足/钱包禁用/订单状态已变更）");
            }
        } catch (Exception e) {
            return R.error("支付异常：" + e.getMessage());
        }
    }

    @PostMapping("/cancelOrder")
    @ApiOperation(value = "取消订单")
    public R cancelOrder(@RequestBody FareOrder order) {
        try {
            if (order.getId() == null) {
                return R.error("订单ID不能为空");
            }

            boolean success = fareOrderService.cancelOrder(order.getId());
            if (success) {
                return R.success("取消成功");
            } else {
                return R.error("取消失败，订单状态可能已变更");
            }
        } catch (Exception e) {
            return R.error("取消订单异常：" + e.getMessage());
        }
    }
}