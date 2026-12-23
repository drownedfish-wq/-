package com.cxx.service.impl;

import com.cxx.entity.Insurance;
import com.cxx.entity.InsuranceOrder;
import com.cxx.mapper.InsuranceMapper;
import com.cxx.mapper.InsuranceOrderMapper;
import com.cxx.service.InsuranceOrderService;
import com.cxx.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 保险订单服务实现类（适配InsuranceOrder实体规范）
 */
@Service
public class InsuranceOrderServiceImpl implements InsuranceOrderService {

    @Autowired
    private InsuranceOrderMapper insuranceOrderMapper;

    @Autowired
    private InsuranceMapper insuranceMapper;

    @Autowired
    private WalletService walletService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InsuranceOrder createInsuranceOrder(Long userId, Long insuranceId, Date startTime, Date endTime) {
        // 1. 严格参数校验
        if (userId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        if (insuranceId == null) {
            throw new RuntimeException("保险ID不能为空");
        }
        if (startTime == null || endTime == null) {
            throw new RuntimeException("保险生效/失效时间不能为空");
        }
        if (startTime.after(endTime)) {
            throw new RuntimeException("生效时间不能晚于失效时间");
        }

        // 2. 查询保险信息
        Insurance insurance = insuranceMapper.selectById(insuranceId);
        if (insurance == null) {
            throw new RuntimeException("保险产品不存在");
        }

        // 3. 第一步：创建待支付订单（状态0），先获取订单ID
        InsuranceOrder pendingOrder = new InsuranceOrder();
        pendingOrder.setUserId(userId);
        pendingOrder.setInsuranceId(insuranceId);
        pendingOrder.setStartTime(startTime);
        pendingOrder.setEndTime(endTime);
        pendingOrder.setTotalPrice(insurance.getPrice());
        pendingOrder.setStatus(0); // 先设为待支付
        pendingOrder.setCreateTime(new Date());
        pendingOrder.setUpdateTime(new Date());

        // 保存待支付订单，获取自增ID
        insuranceOrderMapper.createInsuranceOrder(pendingOrder);
        Long orderId = pendingOrder.getId(); // 需确保mapper返回自增ID
        if (orderId == null) {
            throw new RuntimeException("订单创建失败，未生成订单ID");
        }

        // 4. 第二步：调用钱包扣款（精准关联订单ID）
        String bizId = "insurance_" + orderId; // 格式：insurance_1001
        boolean deductSuccess = walletService.payOrderFromWallet(
                userId,                  // 投保用户ID
                insurance.getPrice(),    // 保险金额（BigDecimal）
                bizId                    // 关联保险订单ID
        );

        // 5. 扣款失败：回滚事务+删除待支付订单
        if (!deductSuccess) {
            throw new RuntimeException("支付失败：钱包余额不足或钱包状态异常");
        }

        // 6. 扣款成功：更新订单状态为已支付（状态1）
        pendingOrder.setStatus(1); // 已支付
        pendingOrder.setUpdateTime(new Date());
        insuranceOrderMapper.updateInsuranceOrderStatus(orderId, 1);

        // 7. 返回最终的已支付订单
        return insuranceOrderMapper.getInsuranceOrderById(orderId);
    }

    @Override
    public List<InsuranceOrder> getInsuranceOrdersByUserId(Long userId) {
        if (userId == null) {
            throw new RuntimeException("用户ID不能为空");
        }
        return insuranceOrderMapper.getInsuranceOrdersByUserId(userId);
    }

    @Override
    public InsuranceOrder getInsuranceOrderById(Long id) {
        if (id == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        return insuranceOrderMapper.getInsuranceOrderById(id);
    }

    @Override
    public boolean updateInsuranceOrderStatus(Long id, Integer status) {
        if (id == null) {
            throw new RuntimeException("订单ID不能为空");
        }
        if (status == null || (status != 0 && status != 1 && status != 2 && status != 3)) {
            throw new RuntimeException("订单状态不合法（仅支持0-待支付、1-已支付、2-已取消、3-已过期）");
        }
        InsuranceOrder order = new InsuranceOrder();
        order.setId(id);
        order.setStatus(status);
        order.setUpdateTime(new Date());
        int result = insuranceOrderMapper.updateInsuranceOrderStatus(id, status);
        return result > 0;
    }

    @Override
    public List<InsuranceOrder> getInsuranceOrdersByInsuranceId(Long insuranceId) {
        if (insuranceId == null) {
            throw new RuntimeException("保险ID不能为空");
        }
        return insuranceOrderMapper.getInsuranceOrdersByInsuranceId(insuranceId);
    }
}