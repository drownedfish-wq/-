package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.GoodsReview;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface GoodsReviewMapper extends BaseMapper<GoodsReview> {

    /**
     * 查询商品评价列表，关联用户昵称和头像
     */
    @Select("SELECT r.*, u.nickname, u.avatar " +
            "FROM goods_review r " +
            "LEFT JOIN user u ON r.user_id = u.id " +
            "WHERE r.goods_id = #{goodsId} AND r.deleted = 0 " +
            "ORDER BY r.create_time DESC")
    List<GoodsReview> selectReviewsWithUser(Long goodsId);
}
