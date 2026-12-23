package com.cxx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.GoodsReview;
import com.cxx.entity.R;
import com.cxx.mapper.GoodsReviewMapper;
import com.cxx.service.GoodsReviewService;
import com.cxx.utils.UserHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GoodsReviewServiceImpl extends ServiceImpl<GoodsReviewMapper, GoodsReview>
        implements GoodsReviewService {

    @Override
    public R getReviews(Long goodsId) {
        List<GoodsReview> list = baseMapper.selectReviewsWithUser(goodsId);
        return R.success(list);
    }

    @Override
    public R addReview(GoodsReview review) {
        try {
            Long userId = UserHolder.getUser().getId();
            review.setUserId(userId);
            // rating 默认 5
            if (review.getRating() == null || review.getRating() < 1 || review.getRating() > 5) {
                review.setRating(5);
            }
            save(review);
            return R.success("评价成功！");
        } catch (Exception e) {
            return R.error("评价提交失败：" + e.getMessage());
        }
    }
}
