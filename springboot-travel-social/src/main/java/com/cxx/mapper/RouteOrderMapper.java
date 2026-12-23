package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.RouteOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RouteOrderMapper extends BaseMapper<RouteOrder> {
    // 根据用户ID查询订单列表
    List<RouteOrder> selectOrdersByUserId(@Param("userId") Long userId);
}