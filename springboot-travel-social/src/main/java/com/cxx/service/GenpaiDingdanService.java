package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.GenpaiDingdan;

import java.util.List;

/**
 * 跟拍订单Service接口
 */
public interface GenpaiDingdanService extends IService<GenpaiDingdan> {

    /**
     * 创建跟拍订单
     * @param genpaiDingdan 订单信息
     * @return 创建结果
     */
    boolean createOrder(GenpaiDingdan genpaiDingdan);

    /**
     * 根据用户ID查询订单列表
     * @param yhId 用户ID
     * @return 订单列表
     */
    List<GenpaiDingdan> getOrdersByUserId(Long yhId);

    /**
     * 根据订单编号查询订单
     * @param ddBh 订单编号
     * @return 订单信息
     */
    GenpaiDingdan getOrderByOrderNo(String ddBh);

    /**
     * 更新订单状态
     * @param ddBh 订单编号
     * @param status 新状态
     * @return 更新结果
     */
    boolean updateOrderStatus(String ddBh, Integer status);

    /**
     * 支付订单
     * @param ddBh 订单编号
     * @return 支付结果
     */
    boolean payOrder(String ddBh);

    /**
     * 删除订单（软删除）
     * @param ddBh 订单编号
     * @return 删除结果
     */
    boolean deleteOrder(String ddBh);
}