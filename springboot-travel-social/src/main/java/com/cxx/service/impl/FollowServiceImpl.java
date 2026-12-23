package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.Blog;
import com.cxx.entity.Follow;
import com.cxx.entity.R;
import com.cxx.entity.User;
import com.cxx.mapper.BlogMapper;
import com.cxx.mapper.FollowMapper;
import com.cxx.mapper.MessageMapper;
import com.cxx.service.FollowService;
import com.cxx.service.UserService;
import com.cxx.utils.UserHolder;
import com.cxx.vo.FriendListVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author cxx
 * @since 2023-07-30
 */
@Service
public class FollowServiceImpl extends ServiceImpl<FollowMapper, Follow> implements FollowService {
    @Resource
    private FollowMapper followMapper;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private MessageMapper messageMapper;
    @Resource
    private UserService userService;

    @Resource
    private BlogMapper blogMapper;

    @Override
    @Transactional
    public R follow(Long followUserId, Boolean isFollow) {
        //获取当前登录用户
        Long userId = UserHolder.getUser().getId();
        String key = "follows:" + userId;
        //1.判断到底是关注还是取关
        if (isFollow) {
            //2.关注,新增数据
            Follow follow = new Follow();
            follow.setUserId(userId).setFollowUserId(followUserId);
            int count = followMapper.insert(follow);
            if (count > 0) {
                //把关注用户id放在redis的set集合中
                stringRedisTemplate.opsForSet().add(key, followUserId.toString());
            }
        } else {
            //3.取关，删除数据
            LambdaQueryWrapper<Follow> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(Follow::getUserId, userId);
            lambdaQueryWrapper.eq(Follow::getFollowUserId, followUserId);
            int count = followMapper.delete(lambdaQueryWrapper);
            if (count > 0) {
                stringRedisTemplate.opsForSet().remove(key, followUserId.toString());
            }
        }
        return R.success();
    }

    @Override
    public R isFollow(Long followUserId) {
        try {
            Long userId = UserHolder.getUser().getId();
            LambdaQueryWrapper<Follow> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(Follow::getUserId, userId);
            lambdaQueryWrapper.eq(Follow::getFollowUserId, followUserId);
            Long count = followMapper.selectCount(lambdaQueryWrapper);
            return R.success(count > 0);
        } catch (Exception e) {
            return R.success(false);
        }
    }

    @Override
    public R followCommons(Long userId) {
        //1.获取当前登录用户
//        Long id = null;
//        try {
//            id = UserHolder.getUser().getId();
//        } finally {
//            String k1 = "follows:" + id;
//            String k2 = "follows:" + userId;
//            Set<String> intersect = stringRedisTemplate.opsForSet().intersect(k1, k2);
//            //2.解析出Id
//            if (intersect == null || intersect.isEmpty()) {
//                Map<String, Object> map = new HashMap<>();
//                map.put("users", Collections.emptyList());
//                return R.success(map);
//            }
//            List<Long> ids = intersect.stream().map(Long::valueOf).collect(Collectors.toList());
//            List<User> users = userService.listByIds(ids);
//            Map<String, Object> map = new HashMap<>();
//            map.put("count", users.size());
//            users.forEach(item -> item.setPassword(""));
//            map.put("users", users);
//            return R.success(map);
//        }
        LambdaQueryWrapper<Follow> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Follow::getUserId, userId);
        final List<Follow> follows = baseMapper.selectList(queryWrapper);
        final List<Long> followIds = follows.stream()
                .map(Follow::getFollowUserId)
                .collect(Collectors.toList());
        if(followIds.size()==0){
            return R.success(Collections.emptyList());
        }
        final List<User> users = userService.listByIds(followIds);
        List<FriendListVO> list = new ArrayList<>();
        users.forEach(user -> {
            final FriendListVO friendListVO = new FriendListVO();
            friendListVO.setId(user.getId());
            friendListVO.setName(user.getUsername());
            friendListVO.setImg(user.getAvatar());
            list.add(friendListVO);
        });
        return R.success(list);
    }

    @Override
    public R getFriendCircle() {
        Set<String> set = stringRedisTemplate.opsForSet().members("follows:" + UserHolder.getUser().getId());
        if (set == null || set.isEmpty()) {
            Map<String, Object> map = new HashMap<>();
            return R.success(Collections.emptyList());
        }
        List<Long> ids = set.stream().map(Long::valueOf).collect(Collectors.toList());
        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        List<Blog> list = new ArrayList<>();
        Map<String, Object> map = new HashMap<>();
        for (Long id : ids) {
            List<Blog> blog = blogMapper.getFriendsList(id);
            User user = userService.getById(id);
            blog.forEach(item -> item.setAvatar(user.getAvatar()));
            blog.forEach(item -> item.setUsername(user.getUsername()));
            list.addAll(blog);
        }
        return R.success(list.stream()
                .sorted(Comparator.comparing(Blog::getCreateTime).reversed()).collect(Collectors.toList()));
    }

    @Override
    @Transactional
    public R cancelFollow(Long followUserId) {
        Long userId = UserHolder.getUser().getId();
        String key = "follows:" + userId;
        //3.取关，删除数据
        LambdaQueryWrapper<Follow> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Follow::getUserId, userId);
        lambdaQueryWrapper.eq(Follow::getFollowUserId, followUserId);
        int count = followMapper.delete(lambdaQueryWrapper);
        if (count > 0) {
            stringRedisTemplate.opsForSet().remove(key, followUserId.toString());
        }
        return R.success("取关成功！");
    }

    //解析html内容中的图片作为封面
    public List<String> getImgSrc(String htmlStr) {
        String img = "";
        Pattern p_image;
        Matcher m_image;
        List<String> pics = new ArrayList<String>();
        String regEx_img = "<img.*src\\s*=\\s*(.*?)[^>]*?>";
        p_image = Pattern.compile(regEx_img, Pattern.CASE_INSENSITIVE);
        m_image = p_image.matcher(htmlStr);
        while (m_image.find()) {
            img = img + "," + m_image.group();
            // Matcher m =
            // Pattern.compile("src=\"?(.*?)(\"|>|\\s+)").matcher(img); //匹配src
            Matcher m = Pattern.compile("src\\s*=\\s*\"?(.*?)(\"|>|\\s+)").matcher(img);
            while (m.find()) {
                pics.add(m.group(1));
            }
        }
        return pics;
    }
}
