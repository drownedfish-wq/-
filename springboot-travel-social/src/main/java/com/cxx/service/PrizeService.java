package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.Prize;
import com.cxx.entity.R;

/**
 * &#064;Title:  PrizeService
 * &#064;Author  cxx
 * &#064;Package  com.cxx.service
 * &#064;Date  2024/5/6 15:04
 * &#064;description:
 */
public interface PrizeService extends IService<Prize> {
    R startLottery(Long prizeId,Long userId);

    R getWinningList();
}
