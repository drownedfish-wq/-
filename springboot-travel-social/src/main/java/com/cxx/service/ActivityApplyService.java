package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.ActivityApply;
import com.cxx.entity.R;

public interface ActivityApplyService extends IService<ActivityApply> {
    R apply(ActivityApply activityApply);

    R joinedCount(Long activityId);

    R getJoinActivityUserList(Long activityId);

    R agreeApply(Long applyId);

    R refuseApply(Long applyId);
}
