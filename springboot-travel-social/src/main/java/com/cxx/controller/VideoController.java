package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.entity.Video;
import com.cxx.service.UserService;
import com.cxx.service.VideoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/video")
@Api(value= "视频相关接口")
public class VideoController {

    @Autowired
    private VideoService videoService;

    @Autowired
    private UserService userService;

    @GetMapping("/getVideoList")
    @ApiOperation(value = "获取所有视频",response = Video.class)
    public R getVideoList(@RequestParam Integer pageNum, @RequestParam Integer pageSize) throws InterruptedException {
        return videoService.getVideoList(pageNum, pageSize);
    }

    @ApiOperation(value = "获取用户收藏的视频",response = Video.class)
    @GetMapping("/getUserSaveVideo")
    public R getUserSaveVideo(){
        return videoService.getUserSaveVideo();
    }

    @GetMapping("/getVideoInfo/{videoId}")
    @ApiOperation(value = "获取视频的信息",response = Video.class)
    public R getVideoInfo(@PathVariable Long videoId){
        return videoService.getVideoInfo(videoId);
    }

    @PostMapping("/save")
    @Transactional
    @ApiOperation(value = "用户发布的视频",response = Video.class)
    public R save(@RequestBody Video video) {
        return videoService.saveVideo(video);
    }

    @GetMapping("/queryVideoByUserId/{userId}")
    @ApiOperation(value = "获取用户发布的视频",response = Video.class)
    public R queryVideoByUserId(@PathVariable Long userId) {
        return videoService.queryVideoByUserId(userId);
    }

    @PutMapping("/like/{videoId}")
    @Transactional
    @ApiOperation(value = "获取用户点赞的视频",response = Video.class)
    public R likeVideo(@PathVariable Long videoId) {
        return videoService.likedVideo(videoId);
    }

    @PutMapping("/collection/{videoId}")
    @ApiOperation(value = "用户收藏视频",response = Video.class)
    public R collectionVideo(@PathVariable Long videoId){
        return videoService.collectionVideo(videoId);
    }
}
