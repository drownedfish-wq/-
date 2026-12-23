package com.cxx.controller;

import cn.hutool.core.lang.UUID;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.dto.ActivityMqDTO;
import com.cxx.entity.*;
import com.cxx.mapper.ActivityApplyMapper;
import com.cxx.mapper.CreditsMapper;
import com.cxx.mapper.UserActivityMapper;
import com.cxx.mapper.UserGroupMapper;
import com.cxx.rabbitmq.PublishService;
import com.cxx.service.*;
import com.cxx.utils.SensitiveWordUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/activity")
@Api("用户活动模块")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private UserService userService;

    @Autowired
    private GroupChatService groupChatService;

    @Autowired
    private UserActivityMapper userActivityMapper;

    @Autowired
    private PublishService publishService;

    @Autowired
    private UserGroupMapper userGroupMapper;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private ActivityApplyService activityApplyService;

    @Autowired
    private ActivityApplyMapper activityApplyMapper;

    @Autowired
    private CreditsMapper creditsMapper;


    @PostMapping("/createActivity")
    @Transactional
    @ApiOperation("用户发布活动")
    public R createActivity(@RequestBody Activity activity) {
        Long userId = activity.getUserId();
        List<SensitiveWord> sensitiveWords = sensitiveWordService.list();
        SensitiveWordUtils.initKeyWord(sensitiveWords);
        Set<String> sensitiveTitle = sensitiveWordService.sensitiveWordFiltering(activity.getActivityTitle());
        Set<String> sensitiveContent = sensitiveWordService.sensitiveWordFiltering(activity.getActivityContent());
        if (!sensitiveContent.isEmpty()) {
            return R.error("内容包含" + sensitiveContent.stream().collect(Collectors.joining(",")) + "敏感词汇，请修改后再提交！");
        }
        if (!sensitiveTitle.isEmpty()) {
            return R.error("标题包含" + sensitiveTitle.stream().collect(Collectors.joining(",")) + "敏感词汇，请修改后再提交！");
        }
        User user = userService.getById(userId);
        activity.setUsername(user.getUsername());
        activity.setUserAvatar(user.getAvatar());
        userInfoService.update().setSql("credits = credits + 10").eq("user_id", userId).update();
        Credits credit = Credits.builder().name("发布活动").color("blue--dark").integral("+10").userId(userId).build();
        creditsMapper.insert(credit);
        activityService.save(activity);
        UserActivity userActivity = new UserActivity();
        userActivity.setUserId(userId);
        userActivity.setActivityId(activity.getId());
        userActivityMapper.insert(userActivity);
        //创建群聊
        GroupChat chat = new GroupChat();
        chat.setName(activity.getActivityTitle());
        chat.setAvatar(user.getAvatar());
        chat.setOwnerId(activity.getUserId());
        chat.setActivityId(activity.getId());//群聊关联活动
        String uuid = UUID.fastUUID().toString();
        chat.setId("group-" + uuid);
        groupChatService.save(chat);
        UserGroup userGroup = new UserGroup();
        userGroup.setUserId(userId);
        userGroup.setGroupId("group-" + uuid);
        userGroupMapper.insert(userGroup);
        return R.success();
    }

    @GetMapping("/getJoinedUserInfo/{acticityId}")
    @ApiOperation("获取已加入的成员")
    public R getJoinedUserInfo(@PathVariable Long acticityId) {
        LambdaQueryWrapper<UserActivity> queryWrapper = new LambdaQueryWrapper<>();
        Long activityUserId = activityService.getById(acticityId).getUserId();
        queryWrapper.eq(UserActivity::getActivityId, acticityId);
        queryWrapper.orderByAsc(UserActivity::getCreateTime);
        List<UserActivity> userActivities = userActivityMapper.selectList(queryWrapper);
        userActivities.forEach(item -> {
            User user = userService.getById(item.getUserId());
            item.setUsername(user.getUsername());
            item.setAvatar(user.getAvatar());
        });
        List<UserActivity> collect = userActivities.stream()
                .filter(item -> activityUserId != item.getUserId())
                .collect(Collectors.toList());
        return R.success(collect);
    }

    @DeleteMapping("/removeJoinedUser")
    @Transactional
    @ApiOperation("发起人移除已经参加的用户")
    public R removeJoinedUser(Long userId, Long acticityId) {
        String activityTitle = activityService.getById(acticityId).getActivityTitle();
        LambdaQueryWrapper<UserActivity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserActivity::getUserId, userId)
                .eq(UserActivity::getActivityId, acticityId);
        userActivityMapper.delete(queryWrapper);
        activityApplyMapper.removeUserById(userId, acticityId);//移除申请的记录
        ActivityMqDTO activityMqDTO = new ActivityMqDTO();
        activityMqDTO.setTo(userService.getById(userId).getEmail());
        activityMqDTO.setSubject("结伴活动");
        activityMqDTO.setContent("很抱歉,发起人已将你移除您参加的" + activityTitle + "的结伴活动！");
        publishService.removeMsg(activityMqDTO);//rabbitmq发送消息
        return R.success();
    }

    @GetMapping("/getActivityList")
    @ApiOperation("获取已经发布的活动")
    public R getActivityList(@RequestParam Integer pageNum,
                             @RequestParam Integer pageSize,
                             @RequestParam String activityName) {
        return activityService.getActivityList(pageNum,pageSize,activityName);
    }

    @GetMapping("/getActivityListByUserId/{userId}")
    @ApiOperation("查询自己发布的结伴活动")
    public R getActivityListByUserId(@PathVariable Long userId) {
        return activityService.getActivityListByUserId(userId);
    }

    @GetMapping("/getActivityInfo/{activityId}")
    @ApiOperation("获取活动详情")
    public R getActivityInfo(@PathVariable Long activityId) {
        return activityService.getActivityInfo(activityId);
    }

    @DeleteMapping("/deleteById/{activityId}")
    @Transactional
    @ApiOperation("用户删除活动")
    public R deleteById(@PathVariable Long activityId) {
        activityService.removeById(activityId);
        LambdaQueryWrapper<UserActivity> UserActivityQueryWrapper = new LambdaQueryWrapper<>();
        LambdaQueryWrapper<ActivityApply> ActivityApplyQueryWrapper = new LambdaQueryWrapper<>();
        UserActivityQueryWrapper.eq(UserActivity::getActivityId, activityId);
        ActivityApplyQueryWrapper.eq(ActivityApply::getApplyActivityId, activityId);
        userActivityMapper.delete(UserActivityQueryWrapper);
        if (activityApplyService.getOne(ActivityApplyQueryWrapper) != null) {
            activityApplyService.remove(ActivityApplyQueryWrapper);
        }
        return R.success();
    }
}
