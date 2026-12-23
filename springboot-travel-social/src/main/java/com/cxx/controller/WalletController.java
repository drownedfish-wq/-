package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.entity.Wallet;
import com.cxx.entity.WalletRecord;
import com.cxx.service.WalletService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * <p>
 * 用户钱包 前端控制器
 * </p>
 *
 * @author cxx
 * @since 2026-01-06
 */
@RestController
@RequestMapping("/wallet")
@Api("钱包服务")
public class WalletController {

    @Autowired
    private WalletService walletService;

    /**
     * 根据用户ID查询钱包余额
     */
    @GetMapping("/getBalance")
    @ApiOperation(value = "查询用户钱包余额", response = Wallet.class)
    public R getBalance(
            @ApiParam("用户ID") @RequestParam("userId") Long userId
    ) {
        try {
            Wallet wallet = walletService.getWalletByUserId(userId);
            // 适配现有R类：成功返回code=1，msg=success，data=钱包对象
            if (wallet != null) {
                return R.success(wallet);
            } else {
                // 用户无钱包时返回默认余额0的钱包对象
                Wallet emptyWallet = new Wallet();
                emptyWallet.setBalance(BigDecimal.ZERO);
                emptyWallet.setUserId(userId);
                return R.success(emptyWallet);
            }
        } catch (Exception e) {
            // 失败返回code=0，msg=异常信息，data=null
            return R.error("查询余额失败：" + e.getMessage());
        }
    }

    /**
     * 查询用户最近收支记录
     */
    @GetMapping("/getRecentRecords")
    @ApiOperation(value = "查询最近收支记录", response = WalletRecord.class)
    public R getRecentRecords(
            @ApiParam("用户ID") @RequestParam("userId") Long userId,
            @ApiParam("查询条数") @RequestParam(defaultValue = "5") Integer limit
    ) {
        try {
            List<WalletRecord> recordList = walletService.getRecentRecords(userId, limit);
            // 直接返回查询结果（空列表也会正常返回）
            return R.success(recordList);
        } catch (Exception e) {
            return R.error("查询最近记录失败：" + e.getMessage());
        }
    }

    /**
     * 查询用户所有收支记录
     */
    @GetMapping("/getAllRecords")
    @ApiOperation(value = "查询所有收支记录", response = WalletRecord.class)
    public R getAllRecords(
            @ApiParam("用户ID") @RequestParam("userId") Long userId
    ) {
        try {
            List<WalletRecord> recordList = walletService.getAllRecords(userId);
            return R.success(recordList);
        } catch (Exception e) {
            return R.error("查询所有记录失败：" + e.getMessage());
        }
    }

    /**
     * 用户充值
     */
    @PostMapping("/recharge")
    @ApiOperation(value = "钱包充值")
    public R recharge(
            @ApiParam("用户ID") @RequestParam("userId") Long userId,
            @ApiParam("充值金额") @RequestParam("amount") BigDecimal amount,
            @ApiParam("充值订单号") @RequestParam("bizId") String bizId
    ) {
        try {
            Boolean result = walletService.recharge(userId, amount, bizId);
            if (result) {
                return R.success("充值成功");
            } else {
                return R.error("充值失败");
            }
        } catch (Exception e) {
            return R.error("充值异常：" + e.getMessage());
        }
    }

    /**
     * 用户提现
     */
    @PostMapping("/withdraw")
    @ApiOperation(value = "钱包提现")
    public R withdraw(
            @ApiParam("用户ID") @RequestParam("userId") Long userId,
            @ApiParam("提现金额") @RequestParam("amount") BigDecimal amount,
            @ApiParam("提现订单号") @RequestParam("bizId") String bizId
    ) {
        try {
            Boolean result = walletService.withdraw(userId, amount, bizId);
            if (result) {
                return R.success("提现申请成功");
            } else {
                return R.error("提现失败（余额不足或钱包禁用）");
            }
        } catch (Exception e) {
            return R.error("提现异常：" + e.getMessage());
        }
    }
}