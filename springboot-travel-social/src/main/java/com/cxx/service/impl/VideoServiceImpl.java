package com.cxx.service.impl;

import cn.hutool.core.util.BooleanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.dto.UserDTO;
import com.cxx.entity.*;
import com.cxx.mapper.CreditsMapper;
import com.cxx.mapper.UserSaveVideoMapper;
import com.cxx.mapper.VideoCommentsMapper;
import com.cxx.mapper.VideoMapper;
import com.cxx.service.SensitiveWordService;
import com.cxx.service.UserInfoService;
import com.cxx.service.UserService;
import com.cxx.service.VideoService;
import com.cxx.utils.SensitiveWordUtils;
import com.cxx.utils.UserHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.sleuth.instrument.async.LazyTraceThreadPoolTaskExecutor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class VideoServiceImpl extends ServiceImpl<VideoMapper, Video> implements VideoService {

    @Resource
    private UserService userService;

    @Resource
    private LazyTraceThreadPoolTaskExecutor traceThreadPoolTaskExecutor;

    @Autowired
    private VideoCommentsMapper videoCommentsMapper;

    @Resource
    private CreditsMapper creditsMapper;

    @Autowired
    private SensitiveWordService sensitiveWordService;

    @Resource
    private UserInfoService userInfoService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private UserSaveVideoMapper userSaveVideoMapper;

//    @Override
//    public R getVideoList(Integer pageNum, Integer pageSize) {
//        IPage<Video> page = new Page<>(pageNum, pageSize);
//        LambdaQueryWrapper<Video> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.orderByDesc(Video::getCreateTime);
//        IPage<Video> videoIPage = baseMapper.selectPage(page, queryWrapper);
//        List<Video> records = videoIPage.getRecords();
//        records.forEach(item -> {
//            Long videoId = item.getId();
//            Long userId = item.getUserId();
//            User user = userService.getById(userId);
//            LambdaQueryWrapper<VideoComments> queryWrapper1 = new LambdaQueryWrapper<>();
//            queryWrapper1.eq(VideoComments::getForeignId, videoId);
//            item.setComment(videoCommentsMapper.selectCount(queryWrapper1));
//            item.setUsername(user.getUsername());
//            item.setAvatar(user.getAvatar());
//        });
//        try {
//            for (Video record : records) {
//                String key1 = "video:liked:" + record.getId();
//                String key2 = "video:collection:" + record.getId();
//                String userId = UserHolder.getUser().getId().toString();
//                Boolean isMember1 = stringRedisTemplate.opsForSet().isMember(key1, userId);
//                Boolean isMember2 = stringRedisTemplate.opsForSet().isMember(key2, userId);
//                record.setIsLike(BooleanUtil.isTrue(isMember1));
//                record.setIsCollection(BooleanUtil.isTrue(isMember2));
//            }
//        } catch (Exception e) {
//            records.forEach(item -> item.setIsLike(false));
//            records.forEach(item -> item.setIsCollection(false));
//            log.error(e.getMessage());
//            return R.success(records);
//        }
//        return R.success(records);
//    }

    @Override
    public R getVideoList(Integer pageNum, Integer pageSize) throws InterruptedException {
        IPage<Video> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Video> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Video::getCreateTime);
        IPage<Video> videoIPage = baseMapper.selectPage(page, queryWrapper);
        List<Video> records = videoIPage.getRecords();
        CountDownLatch countDownLatch = new CountDownLatch(records.size());
        records.forEach(item -> {
            traceThreadPoolTaskExecutor.execute(() -> {
                Long videoId = item.getId();
                Long userId = item.getUserId();
                User user = userService.getById(userId);
                LambdaQueryWrapper<VideoComments> queryWrapper1 = new LambdaQueryWrapper<>();
                queryWrapper1.eq(VideoComments::getForeignId, videoId);
                item.setComment(videoCommentsMapper.selectCount(queryWrapper1));
                item.setUsername(user.getUsername());
                item.setAvatar(user.getAvatar());
            });
            countDownLatch.countDown();
        });
        countDownLatch.await(1, TimeUnit.MINUTES);
        try {
            for (Video record : records) {
                String key1 = "video:liked:" + record.getId();
                String key2 = "video:collection:" + record.getId();
                String userId = UserHolder.getUser().getId().toString();
                Boolean isMember1 = stringRedisTemplate.opsForSet().isMember(key1, userId);
                Boolean isMember2 = stringRedisTemplate.opsForSet().isMember(key2, userId);
                record.setIsLike(BooleanUtil.isTrue(isMember1));
                record.setIsCollection(BooleanUtil.isTrue(isMember2));
            }
        } catch (Exception e) {
            records.forEach(item -> item.setIsLike(false));
            records.forEach(item -> item.setIsCollection(false));
            log.error(e.getMessage());
            return R.success(records);
        }
        return R.success(records);
    }

    @Override
    public R saveVideo(Video video) {
        UserDTO user = UserHolder.getUser();
        List<SensitiveWord> sensitiveWords = sensitiveWordService.list();
        SensitiveWordUtils.initKeyWord(sensitiveWords);
        Set<String> sensitiveTitle = sensitiveWordService.sensitiveWordFiltering(video.getTitle());
        Set<String> sensitiveContent = sensitiveWordService.sensitiveWordFiltering(video.getContent());
        Set<String> sensitiveTag = sensitiveWordService.sensitiveWordFiltering(video.getTag());
        if (!sensitiveContent.isEmpty()) {
            return R.error("内容包含"+sensitiveContent.stream().collect(Collectors.joining(","))+"敏感词汇，请修改后再提交！");
        }
        if (!sensitiveTitle.isEmpty()) {
            return R.error("标题包含"+sensitiveTitle.stream().collect(Collectors.joining(","))+"敏感词汇，请修改后再提交！");
        }
        if (!sensitiveTag.isEmpty()) {
            return R.error("标签包含"+sensitiveTag.stream().collect(Collectors.joining(","))+"敏感词汇，请修改后再提交！");
        }
        Long userId = user.getId();
        User u = userService.getById(userId);
        String username = u.getUsername();
        String avatar = u.getAvatar();
        Video build = Video.builder().userId(userId).avatar(avatar)
                .username(username).title(video.getTitle())
                .content(video.getContent()).url(video.getUrl()).tag(video.getTag()).build();
        baseMapper.insert(build);
        userInfoService.update().setSql("credits = credits + 10").eq("user_id", userId).update();
        Credits credit = Credits.builder().name("发布视频").color("blue--dark").integral("+10").userId(userId).build();
        creditsMapper.insert(credit);
        return R.success();
    }

    @Override
    public R queryVideoByUserId(Long userId) {
        LambdaQueryWrapper<Video> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Video::getUserId, userId);
        queryWrapper.orderByDesc(Video::getCreateTime);
        Long count = baseMapper.selectCount(queryWrapper);
        List<Video> videos = baseMapper.selectList(queryWrapper);
        Map<String, Object> map = new HashMap<>();
        map.put("count", count);
        map.put("list", videos);
        return R.success(map);
    }

    @Override
    public R likedVideo(Long videoId) {
        Long userId = null;
        try {
            userId = UserHolder.getUser().getId();
        } catch (Exception e) {
            return R.error("请先登录!");
        }
        String key = "video:liked:" + videoId;
        Boolean isMember = stringRedisTemplate.opsForSet().isMember(key, userId.toString());
        if (BooleanUtil.isFalse(isMember)) {
            //可以点赞
            boolean isSuccess = update().setSql("liked = liked + 1").eq("id", videoId).update();
            if (BooleanUtil.isTrue(isSuccess)) {
                //存到redis
                stringRedisTemplate.opsForSet().add(key, userId.toString());
            }
        } else {
            //取消点赞
            boolean isSuccess = update().setSql("liked = liked - 1").eq("id", videoId).update();
            if (BooleanUtil.isTrue(isSuccess)) {
                //存到redis
                stringRedisTemplate.opsForSet().remove(key, userId.toString());
            }
        }
        return R.success();
    }

    @Override
    @Transactional
    public R collectionVideo(Long videoId) {
        Long userId = null;
        try {
            userId = UserHolder.getUser().getId();
        } catch (Exception e) {
            return R.error("请先登录!");
        }
        String key = "video:collection:" + videoId;
        Boolean isMember = stringRedisTemplate.opsForSet().isMember(key, userId.toString());
        if (BooleanUtil.isFalse(isMember)) {
            //可以收藏
            boolean isSuccess = update().setSql("collection = collection + 1").eq("id", videoId).update();
            if (BooleanUtil.isTrue(isSuccess)) {
                //存到redis
                stringRedisTemplate.opsForSet().add(key, userId.toString());
                UserSaveVideo video = UserSaveVideo.builder().userId(userId).videoId(videoId).build();
                userSaveVideoMapper.insert(video);
            }
        } else {
            //取消收藏
            boolean isSuccess = update().setSql("collection = collection - 1").eq("id", videoId).update();
            if (BooleanUtil.isTrue(isSuccess)) {
                //删除redis缓存
                stringRedisTemplate.opsForSet().remove(key, userId.toString());
                userSaveVideoMapper
                        .delete(new LambdaQueryWrapper<UserSaveVideo>().eq(UserSaveVideo::getUserId, userId)
                                .eq(UserSaveVideo::getVideoId, videoId));
            }
        }
        return R.success();
    }

    @Override
    public R getVideoInfo(Long videoId) {
        Video video = baseMapper.selectById(videoId);
        User user = userService.getById(video.getUserId());
        video.setUsername(user.getUsername());
        video.setAvatar(user.getAvatar());
        LambdaQueryWrapper<VideoComments> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(VideoComments::getForeignId, videoId);
        video.setComment(videoCommentsMapper.selectCount(queryWrapper));
        try {
            String key1 = "video:liked:" + videoId;
            String key2 = "video:collection:" + videoId;
            String userId = UserHolder.getUser().getId().toString();
            Boolean isMember1 = stringRedisTemplate.opsForSet().isMember(key1, userId);
            Boolean isMember2 = stringRedisTemplate.opsForSet().isMember(key2, userId);
            video.setIsLike(BooleanUtil.isTrue(isMember1));
            video.setIsCollection(BooleanUtil.isTrue(isMember2));
        } catch (Exception e) {
            video.setIsLike(false);
            video.setIsCollection(false);
            log.error(e.getMessage());
            return R.success(video);
        }
        return R.success(video);
    }

    @Override
    public R getUserSaveVideo() {
        try {
            Long userId = UserHolder.getUser().getId();
            LambdaQueryWrapper<UserSaveVideo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(UserSaveVideo::getUserId, userId);
            queryWrapper.orderByDesc(UserSaveVideo::getCreateTime);
            List<UserSaveVideo> userSaveVideos = userSaveVideoMapper.selectList(queryWrapper);
            List<Long> videoIds = userSaveVideos.stream().map(UserSaveVideo::getVideoId).collect(Collectors.toList());
            if (videoIds.size() > 0) {
                List<Video> videos = baseMapper.selectBatchIds(videoIds);
                return R.success(videos);
            }
            return R.success();
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("请先登录！");
        }
    }
}
