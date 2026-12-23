package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.FoodOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FoodOrderMapper extends BaseMapper<FoodOrder> {
    // 根据用户ID查询订单列表
    List<FoodOrder> selectOrdersByUserId(@Param("userId") Long userId);
}