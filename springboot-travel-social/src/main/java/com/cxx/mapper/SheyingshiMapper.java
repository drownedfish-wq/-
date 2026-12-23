package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.Sheyingshi;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 摄影师Mapper接口
 */
@Mapper
public interface SheyingshiMapper extends BaseMapper<Sheyingshi> {

    /**
     * 查询在岗的摄影师列表
     * @return 摄影师列表
     */
    List<Sheyingshi> selectOnDuty();

    /**
     * 根据级别查询摄影师
     * @param jb 级别
     * @return 摄影师列表
     */
    List<Sheyingshi> selectByJb(Integer jb);
}