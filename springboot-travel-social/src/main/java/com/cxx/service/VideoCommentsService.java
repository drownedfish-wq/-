package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.R;
import com.cxx.entity.VideoComments;

public interface VideoCommentsService extends IService<VideoComments> {
    R getCommentList(Long foreignId);

    R like(Long commentId);
}
