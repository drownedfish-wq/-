package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.Activity;
import com.cxx.entity.R;
import com.cxx.entity.User;
import com.cxx.entity.UserActivity;
import com.cxx.mapper.ActivityMapper;
import com.cxx.mapper.UserActivityMapper;
import com.cxx.mapper.UserMapper;
import com.cxx.service.ActivityService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {
    @Resource
    private UserActivityMapper userActivityMapper;
    @Resource
    private UserMapper userMapper;

    @Override
    public R getActivityList(Integer pageNum,Integer pageSize,String activityName) {
        LambdaQueryWrapper<Activity> queryWrapper = new LambdaQueryWrapper<>();
        if (!"".equals(activityName)) {
            queryWrapper.like(Activity::getActivityTitle, activityName).or()
                    .like(Activity::getActivityAddress,activityName).or()
                    .like(Activity::getActivityContent,activityName);
        }
        queryWrapper.orderByDesc(Activity::getCreateTime);
        final Page<Activity> activityPage = new Page<Activity>(pageNum,pageSize);
        final Page<Activity> activityListPage = baseMapper.selectPage(activityPage, queryWrapper);
        List<Activity> activityList = activityListPage.getRecords();
        activityList.forEach(item -> {
            User user = userMapper.selectById(item.getUserId());
            item.setUsername(user.getUsername());
            item.setUserAvatar(user.getAvatar());
        });
        for (Activity activity : activityList) {
            LambdaQueryWrapper<UserActivity> userActivityWrapper = new LambdaQueryWrapper<>();
            userActivityWrapper.eq(UserActivity::getActivityId, activity.getId());
            Long joinCount = userActivityMapper.selectCount(userActivityWrapper);
            activity.setJoinCount(joinCount);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("activityList", activityList);
        return R.success(map);
    }

    @Override
    public R getActivityInfo(Long activityId) {
        Activity activity = baseMapper.selectById(activityId);
        LambdaQueryWrapper<UserActivity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserActivity::getActivityId, activityId);
        queryWrapper.orderByAsc(UserActivity::getCreateTime);
        List<UserActivity> userActivities = userActivityMapper.selectList(queryWrapper);
        List<String> list = new ArrayList<>();
        for (UserActivity userActivity : userActivities) {
            User user = userMapper.selectById(userActivity.getUserId());
            list.add(user.getAvatar());
        }
        User user = userMapper.selectById(activity.getUserId());
        activity.setUserAvatar(user.getAvatar());
        activity.setJoinUserAvatar(list);
        return R.success(activity);
    }

    @Override
    public R getActivityListByUserId(Long userId) {
        LambdaQueryWrapper<Activity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Activity::getUserId,userId);
        queryWrapper.orderByDesc(Activity::getCreateTime);
        List<Activity> activityList = baseMapper.selectList(queryWrapper);
        activityList.forEach(item -> {
            User user = userMapper.selectById(item.getUserId());
            item.setUsername(user.getUsername());
            item.setUserAvatar(user.getAvatar());
        });
        for (Activity activity : activityList) {
            LambdaQueryWrapper<UserActivity> userActivityWrapper = new LambdaQueryWrapper<>();
            userActivityWrapper.eq(UserActivity::getActivityId, activity.getId());
            Long joinCount = userActivityMapper.selectCount(userActivityWrapper);
            activity.setJoinCount(joinCount);
        }
        Map<String, Object> map = new HashMap<>();
        map.put("activityList", activityList);
        map.put("total", activityList.size());
        return R.success(map);
    }
}
