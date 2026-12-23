package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Goods;
import com.cxx.entity.GoodsReview;
import com.cxx.entity.R;
import com.cxx.service.GoodsReviewService;
import com.cxx.service.GoodsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/goods")
public class GoodsController {
    @Autowired
    private GoodsService goodsService;

    @Autowired
    private GoodsReviewService goodsReviewService;

    @GetMapping("/getGoodsList")
    public R getGoodsList(){
        LambdaQueryWrapper<Goods> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Goods::getPrice);
        return R.success(goodsService.list(queryWrapper));
    }

    @GetMapping("/getGoodsInfoById/{id}")
    public R getGoodsInfoById(@PathVariable Long id){
        return R.success(goodsService.getById(id));
    }

    /**
     * 获取商品评价列表
     * GET /goods/getReviews?goodsId=1
     */
    @GetMapping("/getReviews")
    public R getReviews(@RequestParam Long goodsId) {
        return goodsReviewService.getReviews(goodsId);
    }

    /**
     * 提交商品评价
     * POST /goods/addReview
     */
    @PostMapping("/addReview")
    public R addReview(@RequestBody GoodsReview review) {
        return goodsReviewService.addReview(review);
    }
}

