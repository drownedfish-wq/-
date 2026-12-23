package com.cxx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.DesignatedOrder;
import com.cxx.mapper.DesignatedOrderMapper;
import com.cxx.service.DesignatedOrderService;
import org.springframework.stereotype.Service;

/**
 * 代驾订单Service实现类
 */
@Service
public class DesignatedOrderServiceImpl extends ServiceImpl<DesignatedOrderMapper, DesignatedOrder> implements DesignatedOrderService {
}