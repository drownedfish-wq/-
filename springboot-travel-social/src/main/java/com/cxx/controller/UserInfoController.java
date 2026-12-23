package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Comments;
import com.cxx.entity.R;
import com.cxx.entity.User;
import com.cxx.entity.UserInfo;
import com.cxx.service.CommentsService;
import com.cxx.service.UserInfoService;
import com.cxx.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/userInfo")
@Slf4j
public class UserInfoController {
    @Resource
    private UserInfoService userInfoService;

    @Resource
    private UserService userService;

    @Resource
    private CommentsService commentsService;

    @GetMapping("/getUserInfoById")
    public R getUserInfo(Long userId) {
        log.info("获取用户信息...");
        return userInfoService.getUserInfo(userId);
    }



    @GetMapping("/getRecommendUp")
    public R getRecommendUp(@RequestParam Integer pageNum,@RequestParam Integer pageSize){
        return userInfoService.getRecommendUp(pageNum,pageSize);
    }
    //获赞榜单
    @GetMapping("/getLikeRanking")
    public R getLikeRanking(@RequestParam Integer pageNum,@RequestParam Integer pageSize){
        return userInfoService.getLikeRanking(pageNum,pageSize);
    }

    //活跃榜单
    @GetMapping("/getActiveRanking")
    public R getSaveRanking(){
        return userInfoService.getActiveRanking();
    }

    //话痨榜单
    @GetMapping("/getSpeakRanking")
    public R getSpeakRanking(){
        return userInfoService.getSpeakRanking();
    }

    @GetMapping("/getCredits/{userId}")
    public R getCredits(@PathVariable Long userId){
        UserInfo userInfo = userInfoService.getById(userId);
        return R.success(userInfo.getCredits());
    }

    @GetMapping("/getInfo")
    public R getInfo(@RequestParam Long userId) {
        return userService.getInfo(userId);
    }

    @PostMapping("/saveMyInfo")
    @Transactional
    public R saveMyInfo(@RequestBody UserInfo user) {
        String avatar = user.getAvatar();
        String username = user.getUsername();
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(User::getId, user.getUserId());
        userService.update(User.builder().username(username).avatar(avatar).build(), lambdaQueryWrapper);
        userInfoService.updateById(user);
        LambdaQueryWrapper<Comments> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Comments::getUserId, user.getUserId());
        Comments comments = new Comments();
        comments.setUsername(username);
        comments.setAvatar(avatar);
        commentsService.update(comments, queryWrapper);
        return R.success();
    }
}
