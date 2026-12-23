package com.cxx.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.*;
import com.cxx.mapper.*;
import com.cxx.service.UserInfoService;
import com.cxx.utils.RedisConstants;
import com.cxx.vo.RankingVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户信息表 服务实现类
 * </p>
 *
 * @author cxx
 * @since 2023-07-26
 */
@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoService {
    @Resource
    private UserInfoMapper userInfoMapper;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private UserLikeBlogMapper userLikeBlogMapper;
    @Resource
    private UserSaveVideoMapper userSaveVideoMapper;
    @Resource
    private VideoMapper videoMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private CommentsMapper commentsMapper;
    @Resource
    private VideoCommentsMapper videoCommentsMapper;
    @Resource
    private FollowMapper followMapper;
    @Resource
    private BlogMapper blogMapper;

    @Override
    @Transactional
    public R getUserInfo(Long userId) {
        LambdaQueryWrapper<Follow> followQueryWrapper = new LambdaQueryWrapper<>();
        followQueryWrapper.eq(Follow::getFollowUserId, userId);
        Long fans = followMapper.selectCount(followQueryWrapper); //有多少粉丝
        LambdaQueryWrapper<Follow> followCountLambda = new LambdaQueryWrapper<>();
        followCountLambda.eq(Follow::getUserId, userId);
        Long followCount = followMapper.selectCount(followCountLambda); //关注多少人
        Integer likedCount = blogMapper.getLikedCount(userId);
        UserInfo userInfo = new UserInfo();
        userInfo.setUserId(userId).setFollow(followCount).setFans(fans).setLikedCount(likedCount);
        userInfoMapper.updateById(userInfo);
        return R.success(userInfoMapper.selectById(userId));
    }

    //推荐up主
    @Override
    public R getRecommendUp(Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<UserInfo> queryWrappe=new LambdaQueryWrapper<>();
        queryWrappe.orderByDesc(UserInfo::getLikedCount);
        IPage<UserInfo> page=new Page<>(pageNum,pageSize);
        final List<UserInfo> records = userInfoMapper.selectPage(page, queryWrappe).getRecords();
        records.forEach(item->{
            User user = userMapper.selectById(item.getUserId());
            item.setUserId(user.getId());
            item.setUsername(user.getUsername());
            item.setAvatar(user.getAvatar());
        });
        return R.success(records);
    }

    //活跃榜单
    @Override
    public R getActiveRanking() {
        final String likeJson = stringRedisTemplate.opsForValue().get(RedisConstants.ACTIVE_RANKING);
        final List<RankingVO> rankingVOS = JSONObject.parseArray(likeJson, RankingVO.class);
        if (rankingVOS!=null) {
            return R.success(rankingVOS);
        }
        final List<UserLikeBlog> userLikeBlogs = userLikeBlogMapper.selectList(null);
        final List<Long> userIds = userLikeBlogs
                .stream().map(UserLikeBlog::getUserId).distinct().collect(Collectors.toList());
        List<RankingVO> list = new ArrayList<>();
        userIds.forEach(item -> {
            final Long count = userLikeBlogMapper
                    .selectCount(new LambdaQueryWrapper<UserLikeBlog>().eq(UserLikeBlog::getUserId, item));
            User user = userMapper.selectById(item);
            final RankingVO rankingVO = RankingVO.builder().userId(item)
                    .username(user.getUsername())
                    .avatar(user.getAvatar())
                    .likedCount(count * 100).build();
            list.add(rankingVO);
        });
        final List<RankingVO> likeBlogList = list.stream()
                .sorted(Comparator.comparing(RankingVO::getLikedCount).reversed()).limit(9).collect(Collectors.toList());
        stringRedisTemplate.opsForValue().set(RedisConstants.ACTIVE_RANKING, JSONUtil.toJsonStr(likeBlogList),10, TimeUnit.MINUTES);
        return R.success(likeBlogList);
    }

    @Override
    public R getSpeakRanking() {
        final String likeJson = stringRedisTemplate.opsForValue().get(RedisConstants.SPEAK_RANKING);
        final List<RankingVO> rankingVOS = JSONObject.parseArray(likeJson, RankingVO.class);
        if (rankingVOS!=null) {
            return R.success(rankingVOS);
        }
        final List<Comments> comments = commentsMapper.selectList(null);
        final List<Long> userIds = comments.stream().map(Comments::getUserId).distinct().collect(Collectors.toList());
        List<RankingVO> list = new ArrayList<>();
        userIds.stream().forEach(item->{
            final Long userId = item;
            final Long count = commentsMapper
                    .selectCount(new LambdaQueryWrapper<Comments>().eq(Comments::getUserId, userId));
            User user = userMapper.selectById(userId);
            final RankingVO rankingVO = RankingVO.builder().userId(userId)
                    .username(user.getUsername())
                    .avatar(user.getAvatar())
                    .likedCount(count * 100).build();
            list.add(rankingVO);
        });
        final List<RankingVO> likeBlogList = list.stream()
                .sorted(Comparator.comparing(RankingVO::getLikedCount).reversed()).limit(9).collect(Collectors.toList());
        stringRedisTemplate.opsForValue().set(RedisConstants.SPEAK_RANKING, JSONUtil.toJsonStr(likeBlogList),10, TimeUnit.MINUTES);
        return R.success(likeBlogList);
    }

    //获赞榜
    @Override
    public R getLikeRanking(Integer pageNum, Integer pageSize) {
        try {
            final String likeJson = stringRedisTemplate.opsForValue().get(RedisConstants.lIKE_RANKING);
            final List<RankingVO> rankingVOS = JSONObject.parseArray(likeJson, RankingVO.class);
            if (rankingVOS!=null) {
                return R.success(rankingVOS);
            }
            IPage<UserInfo> page = new Page<>(pageNum, pageSize);
            LambdaQueryWrapper<UserInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.orderByDesc(UserInfo::getLikedCount);
            IPage<UserInfo> upList = baseMapper.selectPage(page, queryWrapper);
            List<UserInfo> records = upList.getRecords();
            List<RankingVO> list = new ArrayList<>();
            records.forEach(blog -> {
                Long userId = blog.getUserId();
                User user = userMapper.selectById(userId);
                blog.setUsername(user.getUsername());
                blog.setAvatar(user.getAvatar());
                final RankingVO rankingVO = RankingVO.builder().userId(blog.getUserId())
                        .username(user.getUsername())
                        .avatar(user.getAvatar())
                        .likedCount(Long.valueOf(blog.getLikedCount())).build();
                list.add(rankingVO);
            });
            stringRedisTemplate.opsForValue().set(RedisConstants.lIKE_RANKING, JSONUtil.toJsonStr(list),10, TimeUnit.MINUTES);
            return R.success(list);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
