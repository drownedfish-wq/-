package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.HotelOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface HotelOrderMapper extends BaseMapper<HotelOrder> {
    // 根据用户ID查询订单列表
    List<HotelOrder> selectOrdersByUserId(@Param("userId") Long userId);

    int insertHotelOrder(HotelOrder order);
    
    // 根据订单ID查询订单（只查询必要字段，不查询酒店相关字段）
    HotelOrder selectOrderById(@Param("id") Long id);
    
    // 更新订单状态
    int updateOrderStatus(@Param("id") Long id, @Param("status") Integer status);
}