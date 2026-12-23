package com.cxx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.GenpaiDingdan;
import com.cxx.mapper.GenpaiDingdanMapper;
import com.cxx.service.GenpaiDingdanService;
import com.cxx.service.WalletService;
import com.cxx.utils.OrderNoUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 跟拍订单Service实现类
 */
@Service
public class GenpaiDingdanServiceImpl extends ServiceImpl<GenpaiDingdanMapper, GenpaiDingdan> implements GenpaiDingdanService {

    @Autowired
    private GenpaiDingdanMapper genpaiDingdanMapper;

    @Autowired
    private WalletService walletService;

    @Override
    @Transactional
    public boolean createOrder(GenpaiDingdan genpaiDingdan) {
        // 生成订单编号
        String timeStr = OrderNoUtils.generateTaxiOrderNo().substring(1);
        String orderNo = "FS" + timeStr;
        genpaiDingdan.setDdBh(orderNo);
        // 设置初始状态
        genpaiDingdan.setZt(1);
        genpaiDingdan.setScbz(0);

        // 保存订单
        return save(genpaiDingdan);
    }

    @Override
    public List<GenpaiDingdan> getOrdersByUserId(Long yhId) {
        return genpaiDingdanMapper.selectByYhId(yhId);
    }

    @Override
    public GenpaiDingdan getOrderByOrderNo(String ddBh) {
        return genpaiDingdanMapper.selectByDdBh(ddBh);
    }

    @Override
    @Transactional
    public boolean updateOrderStatus(String ddBh, Integer status) {
        GenpaiDingdan order = getOrderByOrderNo(ddBh);
        if (order != null) {
            order.setZt(status);
            return updateById(order);
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(String ddBh) {
        // 1. 查询订单
        GenpaiDingdan order = getOrderByOrderNo(ddBh);
        
        // 2. 校验订单状态
        if (order == null || order.getZt() != 1) {
            return false;
        }
        
        // 3. 调用钱包扣款（核心改动）
        // 转换金额：分 -> 元
        BigDecimal amount = BigDecimal.valueOf(order.getJe()).divide(BigDecimal.valueOf(100));
        boolean deductSuccess = walletService.payOrderFromWallet(
                order.getYhId(),    // 订单所属用户ID
                amount,             // 订单金额
                "genpai_" + ddBh       // 订单ID作为业务ID
        );
        
        // 4. 扣款失败直接返回
        if (!deductSuccess) {
            return false;
        }
        
        // 5. 扣款成功，更新订单状态
        order.setZt(2);
        return updateById(order);
    }

    @Override
    @Transactional
    public boolean deleteOrder(String ddBh) {
        GenpaiDingdan order = getOrderByOrderNo(ddBh);
        if (order != null) {
            order.setScbz(1);
            return updateById(order);
        }
        return false;
    }
}