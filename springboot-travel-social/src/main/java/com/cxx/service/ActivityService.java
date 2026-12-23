package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.Activity;
import com.cxx.entity.R;

public interface ActivityService extends IService<Activity> {
    R getActivityList(Integer pageNum,Integer pageSize,String activityName);
    R getActivityInfo(Long activityId);

    R getActivityListByUserId(Long userId);
}
