package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.Orders;
import com.cxx.entity.R;

public interface OrderService extends IService<Orders> {
    R getOrderByUserId(Integer status);

    R createOrder(Orders orders);

    R deleteOrder(String orderNo);
}
