package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.Wallet;
import com.cxx.entity.WalletRecord;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 用户钱包表 服务类
 * </p>
 *
 * @author cxx
 * @since 2026-01-06
 */
public interface WalletService extends IService<Wallet> {

    /**
     * 根据用户ID查询钱包信息
     * @param userId 用户ID
     * @return 钱包信息
     */
    Wallet getWalletByUserId(Long userId);

    /**
     * 初始化用户钱包（用户首次访问时创建）
     * @param userId 用户ID
     * @return 钱包信息
     */
    Wallet initWallet(Long userId);

    /**
     * 用户充值
     * @param userId 用户ID
     * @param amount 充值金额
     * @param bizId 充值订单号
     * @return 充值结果
     */
    Boolean recharge(Long userId, BigDecimal amount, String bizId);

    /**
     * 用户提现
     * @param userId 用户ID
     * @param amount 提现金额
     * @param bizId 提现订单号
     * @return 提现结果
     */
    Boolean withdraw(Long userId, BigDecimal amount, String bizId);

    /**
     * 查询用户最近收支记录
     * @param userId 用户ID
     * @param limit 查询条数
     * @return 收支记录列表
     */
    List<WalletRecord> getRecentRecords(Long userId, Integer limit);

    /**
     * 查询用户所有收支记录
     * @param userId 用户ID
     * @return 收支记录列表
     */
    List<WalletRecord> getAllRecords(Long userId);

    Boolean payOrderFromWallet(Long userId, BigDecimal amount, String orderId);
}