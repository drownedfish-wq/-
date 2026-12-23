package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.GenpaiDingdan;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 跟拍订单Mapper接口
 */
@Mapper
public interface GenpaiDingdanMapper extends BaseMapper<GenpaiDingdan> {

    /**
     * 根据用户ID查询订单列表
     * @param yhId 用户ID
     * @return 订单列表
     */
    List<GenpaiDingdan> selectByYhId(Long yhId);

    /**
     * 根据订单编号查询订单
     * @param ddBh 订单编号
     * @return 订单信息
     */
    GenpaiDingdan selectByDdBh(String ddBh);
}