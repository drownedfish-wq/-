package com.cxx.controller;

import cn.hutool.core.util.StrUtil;
import com.cxx.entity.R;
import com.cxx.entity.SensitiveWord;
import com.cxx.entity.VideoComments;
import com.cxx.service.SensitiveWordService;
import com.cxx.service.VideoCommentsService;
import com.cxx.utils.MapApiUtils;
import com.cxx.utils.SensitiveWordUtils;
import com.cxx.utils.UserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/video/comments")
public class VideoCommentsController {

    @Autowired
    private VideoCommentsService videoCommentsService;

    @Autowired
    private MapApiUtils mapApiUtils;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @GetMapping("/getVideoCommentsList/{foreignId}")
    public R getVideoCommentsList(@PathVariable Long foreignId) {
        return videoCommentsService.getCommentList(foreignId);
    }

    /**
     * 用户评论点赞
     */
    @PutMapping("/like/{commentId}")
    public R like(@PathVariable Long commentId) {
        return videoCommentsService.like(commentId);
    }

    @PostMapping("/saveVideoComment")
    public R saveVideoComment(@RequestBody VideoComments videoComments) {
        Long userId = null;
        try {
            userId = UserHolder.getUser().getId();
            List<SensitiveWord> sensitiveWords = sensitiveWordService.list();
            SensitiveWordUtils.initKeyWord(sensitiveWords);
            Set<String> sensitiveWord = sensitiveWordService.sensitiveWordFiltering(videoComments.getContent());
            if (!sensitiveWord.isEmpty()) {
                return R.error("内容包含"+sensitiveWord.stream().collect(Collectors.joining(","))+"敏感词汇，请修改后再提交！");
            }
            videoComments.setUserId(userId);
            String province = mapApiUtils.getLocation(videoComments.getLongitude(), videoComments.getLatitude());
            if (StrUtil.isBlank(province)) {
                return R.error("无法获取用户地理位置信息");
            }
            if (province.equals("[")) {
                province = "未知";
            }
            videoComments.setProvince(province);
            videoCommentsService.save(videoComments);
            return R.success();
        } catch (Exception e) {
            return R.error("请先登录!");
        }
    }
}
