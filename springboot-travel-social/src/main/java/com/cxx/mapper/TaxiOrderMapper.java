package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.TaxiOrder;
import com.cxx.vo.TaxiOrderVO;

import java.util.List;

/**
 * 打车订单Mapper
 */
public interface TaxiOrderMapper extends BaseMapper<TaxiOrder> {
    /**
     * 根据用户ID获取订单列表
     */
    List<TaxiOrderVO> getOrdersByUserId(Long userId);
    
    /**
     * 根据订单ID获取订单详情
     */
    TaxiOrderVO getOrderById(Long id);
}