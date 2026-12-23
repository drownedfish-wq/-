package com.cxx.controller;

import com.cxx.entity.Orders;
import com.cxx.entity.R;
import com.cxx.service.OrderService;
import com.cxx.utils.UserHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/getOrderByUserId")
    public R getOrderByUserId(Integer status){
        return orderService.getOrderByUserId(status);
    }

    @PutMapping("/updateOrderStatus/{orderId}")
    @Transactional
    public R updateOrderStatus(@PathVariable Long orderId){
        try {
            Long userId = UserHolder.getUser().getId();
            orderService.update().setSql("status = 3")
                    .eq("id", orderId)
                    .eq("user_id", userId).update();
            return R.success("确认收货成功！");
        } catch (Exception e) {
            return R.error("确认收货失败！");
        }
    }

    @PostMapping("/create")
    public R createOrder(@RequestBody Orders orders){
        try {
            return orderService.createOrder(orders);
        } catch (RuntimeException e) {
            return R.error(e.getMessage());
        } catch (Exception e) {
            log.error("订单创建接口异常", e);
            return R.error("系统异常，请稍后重试！");
        }
    }

    @DeleteMapping("/deleteOrder/{orderNo}")
    public R deleteOrder(@PathVariable String orderNo){
        return orderService.deleteOrder(orderNo);
    }
}