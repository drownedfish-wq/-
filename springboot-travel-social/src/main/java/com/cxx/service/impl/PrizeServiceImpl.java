package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.*;
import com.cxx.mapper.CreditsMapper;
import com.cxx.mapper.PrizeMapper;
import com.cxx.mapper.UserMapper;
import com.cxx.mapper.WinningMapper;
import com.cxx.service.PrizeService;
import com.cxx.service.UserInfoService;
import com.cxx.utils.SystemConstants;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * &#064;Title:  PrizeServiceImpl
 * &#064;Author  cxx
 * &#064;Package  com.cxx.service.impl
 * &#064;Date  2024/5/6 15:05
 * &#064;description:
 */
@Service
public class PrizeServiceImpl extends ServiceImpl<PrizeMapper, Prize> implements PrizeService {
    private static  final Integer TRY_LOCK_TIME = 1;
    private static  final Integer TRY_LOCK_WAIT_TIME = 5;
    private final CreditsMapper creditsMapper;
    private final UserInfoService userInfoService;
    private final UserMapper userMapper;
    private final WinningMapper winningMapper;
    private final RedissonClient redissonClient;

    public PrizeServiceImpl(CreditsMapper creditsMapper, UserInfoService userInfoService, UserMapper userMapper, WinningMapper winningMapper, RedissonClient redissonClient) {
        this.creditsMapper = creditsMapper;
        this.userInfoService = userInfoService;
        this.userMapper = userMapper;
        this.winningMapper = winningMapper;
        this.redissonClient = redissonClient;
    }

    @Override
    @Transactional
    public R startLottery(Long prizeId,Long userId) {
        final RLock lock = redissonClient.getLock(SystemConstants.LOTTERY_LOCK + userId);
        try {
            final boolean isLock = lock.tryLock(TRY_LOCK_TIME, TRY_LOCK_WAIT_TIME, TimeUnit.SECONDS);
            if (isLock) {
                LambdaQueryWrapper<UserInfo> queryWrapper = new LambdaQueryWrapper<>();
                queryWrapper.eq(UserInfo::getUserId, userId);
                if (userInfoService.getOne(queryWrapper).getCredits() < SystemConstants.CREDITS_COUNT) {
                    return R.error(SystemConstants.CREDITS_ERROR);
                }
                userInfoService.update().setSql(SystemConstants.CREDITS_DEDUCTION)
                        .eq(SystemConstants.CREDITS_DEDUCTION_USERID, userId).update();
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        final Credits creditCountdown = Credits.builder().name(SystemConstants.CREDITS_NAME)
                                .color(SystemConstants.CREDITS_COLOR_DEDUCTION)
                                .integral(SystemConstants.CREDITS_DEDUCTION_COUNT).userId(userId).build();
                        creditsMapper.insert(creditCountdown);
                        final Winning winning = Winning.builder().userId(userId).prizeId(prizeId).build();
                        winningMapper.insert(winning);
                        LambdaQueryWrapper<Prize> prizeLambdaQueryWrapper = new LambdaQueryWrapper<>();
                        prizeLambdaQueryWrapper.eq(Prize::getIndexNum, prizeId);
                        final String name = baseMapper.selectOne(prizeLambdaQueryWrapper).getName();
                        userInfoService.update().setSql(SystemConstants.CREDITS_ADD + Integer.parseInt(name))
                                .eq(SystemConstants.CREDITS_DEDUCTION_USERID, userId).update();
                        final Credits creditAdd = Credits.builder().name(SystemConstants.CREDITS_NAME)
                                .color(SystemConstants.CREDITS_COLOR_ADD)
                                .integral(SystemConstants.CREDITS_DEDUCTION_ADD + Integer.parseInt(name)).userId(userId).build();
                        creditsMapper.insert(creditAdd);
                    }
                });
            }
            return R.success();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public R getWinningList() {
        final List<Winning> winnings = winningMapper.selectList(null);
        winnings.forEach(winning -> {
            LambdaQueryWrapper<Prize> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Prize::getIndexNum, winning.getPrizeId());
            final String name = baseMapper.selectOne(queryWrapper).getName();
            final String username = userMapper.selectById(winning.getUserId()).getUsername();
            SimpleDateFormat sim = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            winning.setMessage("恭喜" + username + "在" + sim.format(winning.getCreateTime()) + "抽到了" + name + "积分");
        });
        return R.success(winnings);
    }
}
