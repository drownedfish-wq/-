package com.cxx.controller;

import com.cxx.entity.Prize;
import com.cxx.entity.R;
import com.cxx.service.PrizeService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * &#064;Title:  PrizeController
 * &#064;Author  cxx
 * &#064;Package  com.cxx.controller
 * &#064;Date  2024/5/6 15:05
 * &#064;description:幸运大转盘控制器
 */
@RestController
@RequestMapping("/prize")
public class PrizeController {
    private final PrizeService prizeService;
    public PrizeController(PrizeService prizeService) {
        this.prizeService = prizeService;
    }
    /**
     * 获取奖品列表
     * 本接口不需要接收任何参数，调用后返回奖品列表。
     * @return R 返回一个结果对象，其中包含了奖品列表。
     */
    @GetMapping("/getPrizeList")
    public R getPrizeList() {
        // 从奖品服务中获取奖品列表
        final List<Prize> list = prizeService.list();
        return R.success(list); // 返回奖品列表的成功结果
    }
    /**
     * 启动抽奖活动
     * @return R 返回抽奖结果的信息
     */
    @PostMapping("/startLottery")
    public R startLottery(@RequestParam Long prizeId,@RequestParam Long userId) {
        // 调用奖品服务开始抽奖
        return prizeService.startLottery(prizeId,userId);
    }
    /**
     * 获取中奖名单列表。
     * <p>该接口无需参数，调用后会返回一个中奖名单列表。</p>
     * @return R 返回中奖名单列表的具体类型，由prizeService的getWinningList方法决定。
     */
    @GetMapping("/getWinningList")
    public R getWinningList() {
        // 调用prizeService中的方法获取中奖名单列表
        return prizeService.getWinningList();
    }
}
