package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.GoodsReview;
import com.cxx.entity.R;

public interface GoodsReviewService extends IService<GoodsReview> {

    /** 查询某商品的评价列表（含用户昵称头像） */
    R getReviews(Long goodsId);

    /** 提交评价 */
    R addReview(GoodsReview review);
}
