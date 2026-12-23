package com.cxx.mapper;

import com.cxx.entity.InsuranceOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 保险订单Mapper
 */
@Mapper
public interface InsuranceOrderMapper {
    /**
     * 创建保险订单
     */
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    void createInsuranceOrder(InsuranceOrder order);
    
    /**
     * 根据用户ID获取保险订单列表
     */
    List<InsuranceOrder> getInsuranceOrdersByUserId(@Param("userId") Long userId);
    
    /**
     * 根据订单ID获取保险订单详情
     */
    InsuranceOrder getInsuranceOrderById(@Param("id") Long id);
    
    /**
     * 更新保险订单状态
     */
    int updateInsuranceOrderStatus(@Param("id") Long id, @Param("status") Integer status);
    
    /**
     * 根据保险ID获取订单列表
     */
    List<InsuranceOrder> getInsuranceOrdersByInsuranceId(@Param("insuranceId") Long insuranceId);
}