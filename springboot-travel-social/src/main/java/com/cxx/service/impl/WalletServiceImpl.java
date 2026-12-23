package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.Wallet;
import com.cxx.entity.WalletRecord;
import com.cxx.mapper.WalletMapper;
import com.cxx.mapper.WalletRecordMapper;
import com.cxx.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 用户钱包表 服务实现类
 * </p>
 *
 * @author cxx
 * @since 2026-01-06
 */
@Service
public class WalletServiceImpl extends ServiceImpl<WalletMapper, Wallet> implements WalletService {

    @Autowired
    private WalletRecordMapper walletRecordMapper;

    /**
     * 根据用户ID查询钱包（不存在则初始化）
     */
    @Override
    public Wallet getWalletByUserId(Long userId) {
        LambdaQueryWrapper<Wallet> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Wallet::getUserId, userId)
                .eq(Wallet::getDeleted, 0);

        Wallet wallet = baseMapper.selectOne(queryWrapper);
        // 钱包不存在则初始化
        if (wallet == null) {
            wallet = initWallet(userId);
        }
        return wallet;
    }

    /**
     * 初始化用户钱包
     */
    @Override
    public Wallet initWallet(Long userId) {
        Wallet wallet = Wallet.builder()
                .userId(userId)
                .balance(BigDecimal.ZERO)
                .freezeBalance(BigDecimal.ZERO)
                .status(true) // 初始状态正常
                .createTime(new Date())
                .updateTime(new Date())
                .deleted(0)
                .build();
        baseMapper.insert(wallet);
        return wallet;
    }

    /**
     * 充值（事务保证原子性）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean recharge(Long userId, BigDecimal amount, String bizId) {
        // 1. 参数校验
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        // 2. 获取钱包
        Wallet wallet = getWalletByUserId(userId);
        if (!wallet.getStatus()) {
            return false; // 钱包禁用
        }

        // 3. 记录充值前余额
        BigDecimal beforeBalance = wallet.getBalance();
        // 4. 更新钱包余额
        wallet.setBalance(beforeBalance.add(amount))
                .setUpdateTime(new Date());
        baseMapper.updateById(wallet);

        // 5. 新增收支记录
        WalletRecord record = WalletRecord.builder()
                .walletId(wallet.getId())
                .userId(userId)
                .amount(amount) // 收入为正
                .type("income")
                .bizType("recharge")
                .bizId(bizId)
                .description("充值¥" + amount)
                .beforeBalance(beforeBalance)
                .afterBalance(wallet.getBalance())
                .tradeTime(new Date())
                .createTime(new Date())
                .deleted(0)
                .build();
        walletRecordMapper.insert(record);

        return true;
    }

    /**
     * 提现（事务保证原子性）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean withdraw(Long userId, BigDecimal amount, String bizId) {
        // 1. 参数校验
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        // 2. 获取钱包
        Wallet wallet = getWalletByUserId(userId);
        if (!wallet.getStatus()) {
            return false; // 钱包禁用
        }

        // 3. 检查余额是否充足
        BigDecimal balance = wallet.getBalance();
        if (balance.compareTo(amount) < 0) {
            return false; // 余额不足
        }

        // 4. 记录提现前余额
        BigDecimal beforeBalance = balance;
        // 5. 更新钱包余额
        wallet.setBalance(balance.subtract(amount))
                .setUpdateTime(new Date());
        baseMapper.updateById(wallet);

        // 6. 新增收支记录
        WalletRecord record = WalletRecord.builder()
                .walletId(wallet.getId())
                .userId(userId)
                .amount(amount.negate()) // 支出为负
                .type("expense")
                .bizType("withdraw")
                .bizId(bizId)
                .description("提现¥" + amount)
                .beforeBalance(beforeBalance)
                .afterBalance(wallet.getBalance())
                .tradeTime(new Date())
                .createTime(new Date())
                .deleted(0)
                .build();
        walletRecordMapper.insert(record);

        return true;
    }

    /**
     * 查询最近收支记录
     */
    @Override
    public List<WalletRecord> getRecentRecords(Long userId, Integer limit) {
        LambdaQueryWrapper<WalletRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WalletRecord::getUserId, userId)
                .eq(WalletRecord::getDeleted, 0)
                .orderByDesc(WalletRecord::getTradeTime)
                .last("LIMIT " + limit); // 限制查询条数

        return walletRecordMapper.selectList(queryWrapper);
    }

    /**
     * 查询所有收支记录
     */
    @Override
    public List<WalletRecord> getAllRecords(Long userId) {
        LambdaQueryWrapper<WalletRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(WalletRecord::getUserId, userId)
                .eq(WalletRecord::getDeleted, 0)
                .orderByDesc(WalletRecord::getTradeTime);

        return walletRecordMapper.selectList(queryWrapper);
    }

    // 新增：订单支付扣款核心实现
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean payOrderFromWallet(Long userId, BigDecimal amount, String orderId) {
        // 1. 参数校验
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        // 2. 获取用户钱包
        Wallet wallet = getWalletByUserId(userId);
        if (!wallet.getStatus()) {
            return false; // 钱包禁用
        }

        // 3. 检查余额是否充足
        BigDecimal balance = wallet.getBalance();
        if (balance.compareTo(amount) < 0) {
            return false; // 余额不足
        }

        // 4. 扣减余额
        BigDecimal beforeBalance = balance;
        wallet.setBalance(balance.subtract(amount))
                .setUpdateTime(new Date());
        baseMapper.updateById(wallet);

        // 5. 生成扣款记录
        WalletRecord record = WalletRecord.builder()
                .walletId(wallet.getId())
                .userId(userId)
                .amount(amount.negate()) // 支出为负数
                .type("expense")
                .bizType("order_pay") // 业务类型：订单支付
                .bizId(orderId) // 关联订单ID
                .description("订单支付¥" + amount + "，订单号：" + orderId)
                .beforeBalance(beforeBalance)
                .afterBalance(wallet.getBalance())
                .tradeTime(new Date())
                .createTime(new Date())
                .deleted(0)
                .build();
        walletRecordMapper.insert(record);

        return true;
    }
}