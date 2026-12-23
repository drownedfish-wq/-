package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.ActivityApply;
import com.cxx.entity.RealNameAuthentication;
import com.cxx.entity.R;
import com.cxx.service.ActivityApplyService;
import com.cxx.service.FaceAuthenticationService;
import com.cxx.utils.UserHolder;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/activityApply")
@Api("活动申请模块")
public class ActivityApplyController {

    @Autowired
    private ActivityApplyService activityApplyService;

    @Autowired
    private FaceAuthenticationService faceAuthenticationService;

    @PostMapping("/apply")
    @ApiOperation("活动申请")
    public R apply(@RequestBody ActivityApply activityApply) {
        return activityApplyService.apply(activityApply);
    }

    @GetMapping("/selectUserIsFace")
    public R selectUserIsFace() {
        Long userId = UserHolder.getUser().getId();
        LambdaQueryWrapper<RealNameAuthentication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RealNameAuthentication::getUserId, userId);
        RealNameAuthentication realNameAuthentication = faceAuthenticationService.getOne(queryWrapper);
        if (null== realNameAuthentication) {
            return R.error("亲，您还未进行实名认证！为了考虑用户的安全，暂不允许发布结伴活动！" +
                    "若想发布结伴活动，请您先去实名认证后发布！");
        }
        return R.success();
    }


    @GetMapping("/joinSelectUserIsFace")
    public R joinSelectUserIsFace() {
        Long userId = UserHolder.getUser().getId();
        LambdaQueryWrapper<RealNameAuthentication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RealNameAuthentication::getUserId, userId);
        RealNameAuthentication realNameAuthentication = faceAuthenticationService.getOne(queryWrapper);
        if (realNameAuthentication == null) {
            return R.error("亲，您还未进行实名认证！为了考虑用户的安全，暂不允许参加结伴活动！" +
                    "若想加入结伴活动，请您先去实名认证后发布！");
        }
        return R.success();
    }

    @GetMapping("/getJoinActivityUserList/{activityId}")
    @ApiOperation("获取申请参加活动待审核的用户")
    public R getJoinActivityUserList(@PathVariable Long activityId) {
        return activityApplyService.getJoinActivityUserList(activityId);
    }

    //同意用户申请
    @PutMapping("/agreeApply/{applyId}")
    @Transactional
    @ApiOperation("同意用户申请")
    public R agreeApply(@PathVariable Long applyId) {
        return activityApplyService.agreeApply(applyId);
    }

    //拒绝用户申请
    @PutMapping("/refuseApply/{applyId}")
    @Transactional
    @ApiOperation("拒绝用户申请")
    public R refuseApply(@PathVariable Long applyId) {
        return activityApplyService.refuseApply(applyId);
    }

    @GetMapping("/joinedCount/{activityId}")
    @ApiOperation("获取已参加人数")
    public R joinedCount(@PathVariable Long activityId) {
        return activityApplyService.joinedCount(activityId);
    }
}
