package com.cxx.service.impl;

import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.*;
import com.cxx.mapper.CommentsMapper;
import com.cxx.mapper.UserMapper;
import com.cxx.service.CommentsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.service.SensitiveWordService;
import com.cxx.utils.MapApiUtils;
import com.cxx.utils.SensitiveWordUtils;
import com.cxx.utils.UserHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户评论表 服务实现类
 * </p>
 *
 * @author cxx
 * @since 2024-10-13
 */
@Service
@Slf4j
public class CommentsServiceImpl extends ServiceImpl<CommentsMapper, Comments> implements CommentsService {
    @Resource
    private CommentsMapper commentsMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private SensitiveWordService sensitiveWordService;
    @Resource
    private MapApiUtils mapApiUtils;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public R saveComments(Comments comments) throws IOException {
        Long userId = UserHolder.getUser().getId();
        List<SensitiveWord> sensitiveWords = sensitiveWordService.list();
        SensitiveWordUtils.initKeyWord(sensitiveWords);
        Set<String> sensitiveWord = sensitiveWordService.sensitiveWordFiltering(comments.getContent());
        if (!sensitiveWord.isEmpty()) {
            return R.error("内容包含" + sensitiveWord.stream().collect(Collectors.joining(",")) + "敏感词汇，请修改后再提交！");
        }
        String province = mapApiUtils.getLocation(comments.getLongitude(), comments.getLatitude());
        if (StrUtil.isEmpty(province)) {
            return R.error("获取ip归属地失败！");
        }
        if (province.equals("[")) {
            province = "未知";
        }
        comments.setUserId(userId);
        comments.setProvince(province);
        commentsMapper.insert(comments);
        return R.success();
    }

    @Override
    public R getComments(Long foreignId) {
        Map<String, Object> map = new HashMap<>();
        LambdaQueryWrapper<Comments> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Comments::getForeignId, foreignId);
        lambdaQueryWrapper.orderByDesc(Comments::getCreateTime);
        List<Comments> comments = commentsMapper.selectList(lambdaQueryWrapper);
        comments.forEach(item -> {
            Long userId = item.getUserId();
            User user = userMapper.selectById(userId);
            item.setUsername(user.getUsername());
            item.setAvatar(user.getAvatar());
        });
        List<Comments> rootComments = comments.stream().filter(comment -> comment.getParentId() == null).collect(Collectors.toList());
        for (Comments rootComment : rootComments) {
            rootComment.setChildren(comments.stream()
                    .filter(comment -> rootComment.getId().equals(comment.getParentId())).collect(Collectors.toList()));
        }
        try {
            for (Comments record : rootComments) {
                String key = "blogComment:liked:" + record.getId();
                String userId = UserHolder.getUser().getId().toString();
                Boolean isMember = stringRedisTemplate.opsForSet().isMember(key, userId);
                record.setIsLike(BooleanUtil.isTrue(isMember));
                record.getChildren().forEach(item -> {
                    String key1 = "blogComment:liked:" + item.getId();
                    Boolean isMember1 = stringRedisTemplate.opsForSet().isMember(key1, userId);
                    item.setIsLike(BooleanUtil.isTrue(isMember1));
                });
            }
        } catch (Exception e) {
            for (Comments record : rootComments) {
                record.setIsLike(BooleanUtil.isTrue(false));
                record.getChildren().forEach(item -> item.setIsLike(false));
            }
            log.error(e.getMessage());
            map.put("count", commentsMapper.selectCount(lambdaQueryWrapper));
            map.put("comments", rootComments);
            return R.success(map);
        }
        map.put("count", commentsMapper.selectCount(lambdaQueryWrapper));
        map.put("comments", rootComments);
        return R.success(map);
    }

    @Override
    public R getCommentByUserId() {
        Long userId = UserHolder.getUser().getId();
        LambdaQueryWrapper<Comments> commentsLambdaQueryWrapper = new LambdaQueryWrapper<>();
        commentsLambdaQueryWrapper.eq(Comments::getUserId, userId);
        Long count = commentsMapper.selectCount(commentsLambdaQueryWrapper);
        return R.success(count);
    }

    @Override
    public R likeComment(Long commentId) {
        Long userId = null;
        try {
            userId = UserHolder.getUser().getId();
        } catch (Exception e) {
            return R.error("请先登录!");
        }
        String key = "blogComment:liked:" + commentId;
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

