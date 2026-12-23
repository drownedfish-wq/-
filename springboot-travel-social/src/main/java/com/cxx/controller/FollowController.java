package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.service.FollowService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author cxx
 * @since 2024-07-30
 */
@RestController
@RequestMapping("/follow")
public class FollowController {
    @Resource
    private FollowService followService;

    @PutMapping("/{id}/{isFollow}")
    public R follow(@PathVariable("id") Long followUserId, @PathVariable("isFollow") Boolean isFollow) {
        return followService.follow(followUserId, isFollow);
    }

    @GetMapping("/or/not")
    public R isFollow(Long followUserId) {
        return followService.isFollow(followUserId);
    }

    @GetMapping("/common")
    public R FollowCommon(@RequestParam Long userId) {
        return followService.followCommons(userId);
    }

    @GetMapping("/friendCircle")
    public R friendCircle() {
        return followService.getFriendCircle();
    }

    @DeleteMapping("/cancelFollow/{followUserId}")
    public R cancelFollow(@PathVariable Long followUserId){
        return followService.cancelFollow(followUserId);
    }
}

