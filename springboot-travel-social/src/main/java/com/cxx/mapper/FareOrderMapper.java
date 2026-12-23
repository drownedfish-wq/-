package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.FareOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FareOrderMapper extends BaseMapper<FareOrder> {
    // 根据用户ID查询订单列表
    List<FareOrder> selectOrdersByUserId(@Param("userId") Long userId);
}