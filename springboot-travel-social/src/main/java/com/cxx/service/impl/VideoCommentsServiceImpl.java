package com.cxx.service.impl;

import cn.hutool.core.util.BooleanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.R;
import com.cxx.entity.User;
import com.cxx.entity.VideoComments;
import com.cxx.mapper.UserMapper;
import com.cxx.mapper.VideoCommentsMapper;
import com.cxx.service.VideoCommentsService;
import com.cxx.utils.UserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VideoCommentsServiceImpl extends ServiceImpl<VideoCommentsMapper, VideoComments> implements VideoCommentsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public R getCommentList(Long foreignId) {
        LambdaQueryWrapper<VideoComments> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(VideoComments::getForeignId, foreignId);
        lambdaQueryWrapper.orderByDesc(VideoComments::getCreateTime);
        List<VideoComments> comments = baseMapper.selectList(lambdaQueryWrapper);
        comments.forEach(item -> {
            Long userId = item.getUserId();
            User user = userMapper.selectById(userId);
            item.setUsername(user.getUsername());
            item.setAvatar(user.getAvatar());
        });
        List<VideoComments> rootComments = comments.stream()
                .filter(comment -> comment.getParentId() == null).collect(Collectors.toList());
        for (VideoComments rootComment : rootComments) {
            rootComment.setChildren(comments.stream()
                    .filter(comment -> rootComment.getId().equals(comment.getParentId())).collect(Collectors.toList()));
        }
        try {
            for (VideoComments record : rootComments) {
                String key = "videoComment:liked:" + record.getId();
                String userId = UserHolder.getUser().getId().toString();
                Boolean isMember = stringRedisTemplate.opsForSet().isMember(key, userId);
                record.setIsLike(BooleanUtil.isTrue(isMember));
                record.getChildren().forEach(item -> {
                    String key1 = "videoComment:liked:" + item.getId();
                    Boolean isMember1 = stringRedisTemplate.opsForSet().isMember(key1, userId);
                    item.setIsLike(BooleanUtil.isTrue(isMember1));
                });
            }
        } catch (Exception e) {
            for (VideoComments record : rootComments) {
                record.setIsLike(BooleanUtil.isTrue(false));
                record.getChildren().forEach(item -> item.setIsLike(false));
            }
            log.error(e.getMessage());
            return R.success(rootComments);
        }
        return R.success(rootComments);
    }

    @Override
    public R like(Long commentId) {
        Long userId = null;
        try {
            userId = UserHolder.getUser().getId();
        } catch (Exception e) {
            return R.error("请先登录!");
        }
        String key = "videoComment:liked:" + commentId;
        Boolean isMember = stringRedisTemplate.opsForSet().isMember(key, userId.toString());
        if (BooleanUtil.isFalse(isMember)) {
            //可以点赞
            boolean isSuccess = update().setSql("liked = liked + 1").eq("id", commentId).update();
            if (BooleanUtil.isTrue(isSuccess)) {
                //存到redis
                stringRedisTemplate.opsForSet().add(key, userId.toString());
            }
        } else {
            //取消点赞
            boolean isSuccess = update().setSql("liked = liked - 1").eq("id", commentId).update();
            if (BooleanUtil.isTrue(isSuccess)) {
                //存到redis
                stringRedisTemplate.opsForSet().remove(key, userId.toString());
            }
        }
        return R.success();
    }
}
