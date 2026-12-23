package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.dto.ActivityMqDTO;
import com.cxx.entity.*;
import com.cxx.mapper.*;
import com.cxx.rabbitmq.PublishService;
import com.cxx.service.ActivityApplyService;
import com.cxx.service.FaceAuthenticationService;
import com.cxx.service.UserService;
import com.cxx.utils.UserHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class ActivityApplyServiceImpl extends ServiceImpl<ActivityApplyMapper, ActivityApply> implements ActivityApplyService {
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private PublishService publishService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserGroupMapper userGroupMapper;
    @Autowired
    private GroupChatMapper groupChatMapper;
    @Autowired
    private UserActivityMapper userActivityMapper;
    @Autowired
    private FaceAuthenticationService faceAuthenticationService;

    @Override
    public R apply(ActivityApply activityApply) {
        try {
            Long userId = UserHolder.getUser().getId();
            LambdaQueryWrapper<Activity> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Activity::getId, activityApply.getApplyActivityId());
            Activity activity = activityMapper.selectOne(queryWrapper);
            if (activity == null) {
                return R.error("结伴活动不存在！");
            }
            LambdaQueryWrapper<UserActivity> userActivityLambdaQueryWrapper = new LambdaQueryWrapper<>();
            userActivityLambdaQueryWrapper.eq(UserActivity::getActivityId, activityApply.getApplyActivityId());
            Long joinedCount = userActivityMapper.selectCount(userActivityLambdaQueryWrapper);
            Integer wishCount = activity.getWishCount();
            if (wishCount <= joinedCount) {
                return R.error("结伴活动已满员！");
            }
            String givenTimeStr = activity.getActivityTime();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日HH时mm分");
            Date givenTime = null;
            try {
                givenTime = sdf.parse(givenTimeStr);
            } catch (ParseException e) {
                log.error(e.getMessage());
                return R.error("服务异常！");
            }
            Date currentTime = new Date();
            if (currentTime.compareTo(givenTime) > 0) {
                return R.error("结伴活动时间已过期！");
            }
            activityApply.setApplyUserId(userId);
            activityApply.setActivityUserId(activity.getUserId());
            baseMapper.insert(activityApply);
            return R.success();
        } catch (Exception e) {
            log.error(e.getMessage());
            return R.error("请先登录在操作！");
        }
    }

    @Override
    public R joinedCount(Long activityId) {
        try {
            Long userId = UserHolder.getUser().getId();
            LambdaQueryWrapper<UserActivity> userActivityLambdaQueryWrapper = new LambdaQueryWrapper<>();
            userActivityLambdaQueryWrapper.eq(UserActivity::getActivityId, activityId);
            Long joinedCount = userActivityMapper.selectCount(userActivityLambdaQueryWrapper);
            Integer wishCount = activityMapper.selectById(activityId).getWishCount();
            LambdaQueryWrapper<UserActivity> userActivityQueryWrapper = new LambdaQueryWrapper<>();
            userActivityQueryWrapper
                    .eq(UserActivity::getUserId, userId)
                    .eq(UserActivity::getActivityId, activityId);
            UserActivity userActivity = userActivityMapper.selectOne(userActivityQueryWrapper);
            LambdaQueryWrapper<ActivityApply> activityApplyLambdaQueryWrapper = new LambdaQueryWrapper<>();
            activityApplyLambdaQueryWrapper
                    .eq(ActivityApply::getApplyUserId, userId)
                    .eq(ActivityApply::getApplyActivityId, activityId)
                    .eq(ActivityApply::getAgree, 0);
            ActivityApply activityApply = baseMapper.selectOne(activityApplyLambdaQueryWrapper);
            LambdaQueryWrapper<ActivityApply> userActivityRefuseQueryWrapper = new LambdaQueryWrapper<>();
            userActivityRefuseQueryWrapper
                    .eq(ActivityApply::getApplyUserId, userId)
                    .eq(ActivityApply::getApplyActivityId, activityId)
                    .eq(ActivityApply::getAgree, 2);
            ActivityApply refuseActivity = baseMapper.selectOne(userActivityRefuseQueryWrapper);
            String givenTimeStr = activityMapper.selectById(activityId).getActivityTime();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日HH时mm分");
            Date givenTime = null;
            try {
                givenTime = sdf.parse(givenTimeStr);
            } catch (ParseException e) {
                log.error(e.getMessage());
                return R.error("服务异常！");
            }
            Date currentTime = new Date();
            if (currentTime.compareTo(givenTime) > 0) {
                return R.error("结伴活动时间已过期！");
            }
            if (activityApply != null) {
                return R.error("您的申请已提交,请耐心等待发起人同意！");
            }
            if (userActivity != null) {
                return R.error("您已成功参加该结伴活动,请勿重复参加！");
            }
            if (refuseActivity != null) {
                return R.error("参加失败,申请人已拒绝您参加该结伴活动！");
            }
            if (wishCount <= joinedCount) {
                return R.error("结伴活动已满员！");
            }
            return R.success();
        } catch (Exception e) {
            return R.error("请先登录！");
        }
    }

    @Override
    public R getJoinActivityUserList(Long activityId) {
        LambdaQueryWrapper<ActivityApply> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActivityApply::getApplyActivityId, activityId).eq(ActivityApply::getAgree, 0);
        List<ActivityApply> activityApplies = baseMapper.selectList(queryWrapper);//该活动对应的待审核的用户
        activityApplies.forEach(item -> {
            Long userId = item.getApplyUserId();
            User user = userMapper.selectById(userId);
            item.setUsername(user.getUsername());
            item.setAvatar(user.getAvatar());
        });
        return R.success(activityApplies);
    }

    //同意用户结伴申请
    @Override
    @Transactional
    public R agreeApply(Long applyId) {
        ActivityApply activityApply = baseMapper.selectById(applyId);
        Activity activity = activityMapper.selectById(activityApply.getApplyActivityId());
        LambdaQueryWrapper<UserActivity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserActivity::getActivityId, activityApply.getApplyActivityId());
        Long joinedConut = userActivityMapper.selectCount(queryWrapper);//已经参加的人数
        Integer wishCount = activity.getWishCount();//活动希望人数
        String activityTitle = activity.getActivityTitle();
        if (wishCount <= joinedConut) {
            return R.error("结伴活动已满员！");
        }
        UserActivity userActivity = new UserActivity();
        userActivity.setUserId(activityApply.getApplyUserId());
        userActivity.setActivityId(activityApply.getApplyActivityId());
        int insert = userActivityMapper.insert(userActivity);
        if (insert > 0) {
            baseMapper.updateById(applyId);
        }
        //申请成功自动入群
        LambdaQueryWrapper<GroupChat> queryWrapper1 = new LambdaQueryWrapper<>();
        queryWrapper1.eq(GroupChat::getActivityId, activity.getId());
        String groupId = groupChatMapper.selectOne(queryWrapper1).getId();
        UserGroup userGroup=new UserGroup();
        userGroup.setUserId(activityApply.getApplyUserId());
        userGroup.setGroupId(groupId);
        userGroupMapper.insert(userGroup);
        User user = userService.getById(activityApply.getApplyUserId());
        ActivityMqDTO activityMqDTO = new ActivityMqDTO();
        activityMqDTO.setTo(user.getEmail());
        activityMqDTO.setSubject("结伴活动申请成功");
        activityMqDTO.setContent("发起人已同意您申请的" + activityTitle + "的结伴申请,快去进一步沟通交流吧！");
        userService.sendMsg(activityMqDTO.getTo(),
                activityMqDTO.getSubject(),
                activityMqDTO.getContent());
//        publishService.agreeMsg(activityMqDTO);//mq发送消息推送
        return R.success();
    }

    //拒绝用户结伴申请
    @Override
    public R refuseApply(Long applyId) {
        if (applyId == null) {
            return R.error("申请不存在");
        }
        ActivityApply activityApply = baseMapper.selectById(applyId);
        String activityTitle = activityMapper.selectById(activityApply.getApplyActivityId()).getActivityTitle();
        baseMapper.refuseApplyById(applyId);
        User user = userService.getById(activityApply.getApplyUserId());
        ActivityMqDTO activityMqDTO = new ActivityMqDTO();
        activityMqDTO.setTo(user.getEmail());
        activityMqDTO.setSubject("结伴活动申请失败");
        activityMqDTO.setContent("发起人拒绝了您申请的" + activityTitle + "的结伴申请,下次有机会再一起吧！");
        publishService.refuseMsg(activityMqDTO);//mq发送消息推送
        return R.success();
    }
}
