package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.R;
import com.cxx.entity.Video;

public interface VideoService extends IService<Video> {
    R getVideoList(Integer pageNum, Integer pageSize) throws InterruptedException;

    R saveVideo(Video video);

    R queryVideoByUserId(Long userId);

    R likedVideo(Long videoId);

    R collectionVideo(Long videoId);

    R getVideoInfo(Long videoId);

    R getUserSaveVideo();
}
