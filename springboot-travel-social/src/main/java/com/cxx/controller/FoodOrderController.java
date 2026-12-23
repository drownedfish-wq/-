package com.cxx.controller;

import com.cxx.entity.Food;
import com.cxx.entity.FoodOrder;
import com.cxx.entity.R;
import com.cxx.mapper.FoodMapper;
import com.cxx.service.FoodOrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/foodOrder")
@Api("美食订单服务")
public class FoodOrderController {

    @Autowired
    private FoodOrderService foodOrderService;

    @Autowired
    private FoodMapper foodMapper;

    /**
     * 根据用户ID获取订单列表
     */
    @GetMapping("/getOrdersByUserId")
    @ApiOperation(value = "根据用户ID获取订单列表", response = FoodOrder.class)
    public R getOrdersByUserId(@RequestParam("userId") Long userId) {
        try {
            if (userId == null) {
                return R.error("用户ID不能为空");
            }
            List<FoodOrder> orders = foodOrderService.getOrdersByUserId(userId);
            return R.success(orders);
        } catch (Exception e) {
            return R.error("查询美食订单失败：" + e.getMessage());
        }
    }

    /**
     * 创建订单
     */
    @PostMapping("/createOrder")
    @ApiOperation(value = "创建订单", response = FoodOrder.class)
    public R createOrder(@RequestBody FoodOrder order) {
        try {
            // 基础参数校验
            if (order.getFoodId() == null || order.getUserId() == null) {
                return R.error("美食ID和用户ID不能为空");
            }

            // 根据foodId获取美食信息
            Food food = foodMapper.selectById(order.getFoodId());
            if (food != null) {
                order.setFoodName(food.getName());
                order.setFoodImage(food.getImage());
                order.setPrice(food.getPrice());
            } else {
                return R.error("美食信息不存在");
            }

            // 补充创建时间
            order.setCreateTime(new Date());
            FoodOrder createdOrder = foodOrderService.createOrder(order);
            return R.success(createdOrder);
        } catch (Exception e) {
            return R.error("创建美食订单失败：" + e.getMessage());
        }
    }

    /**
     * 支付订单
     */
    @PostMapping("/payOrder")
    @ApiOperation(value = "支付订单")
    public R payOrder(@RequestBody FoodOrder order) {
        try {
            if (order.getId() == null) {
                return R.error("订单ID不能为空");
            }

            boolean success = foodOrderService.payOrder(order.getId());
            if (success) {
                return R.success("美食订单支付成功");
            } else {
                // 精准提示失败原因
                return R.error("支付失败（余额不足/钱包禁用/订单状态已变更）");
            }
        } catch (Exception e) {
            return R.error("美食订单支付异常：" + e.getMessage());
        }
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancelOrder")
    @ApiOperation(value = "取消订单")
    public R cancelOrder(@RequestBody FoodOrder order) {
        try {
            if (order.getId() == null) {
                return R.error("订单ID不能为空");
            }

            boolean success = foodOrderService.cancelOrder(order.getId());
            if (success) {
                return R.success("美食订单取消成功");
            } else {
                return R.error("取消失败，订单状态可能已变更");
            }
        } catch (Exception e) {
            return R.error("取消美食订单异常：" + e.getMessage());
        }
    }
}