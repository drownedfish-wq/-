package com.cxx.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cxx.entity.ActivityApply;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ActivityApplyMapper extends BaseMapper<ActivityApply> {
    int updateById(@Param("id") Long id);
    int refuseApplyById(@Param("id") Long id);
    int removeUserById(@Param("userId") Long userId,@Param("activityId") Long activityId);

}
