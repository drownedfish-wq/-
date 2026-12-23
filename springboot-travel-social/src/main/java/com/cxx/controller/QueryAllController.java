package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cxx.entity.*;
import com.cxx.service.BlogService;
import com.cxx.service.FollowService;
import com.cxx.service.UserInfoService;
import com.cxx.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/queryAll")
public class QueryAllController {
    @Autowired
    private BlogService blogService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserInfoService userInfoService;
    @Autowired
    private FollowService followService;

    //搜索联想
    @GetMapping("/searchByKey")
    public R searchByKey(String key, String type) {
        if (!"".equals(key)) {
            LambdaQueryWrapper<Blog> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.like(Blog::getContent, key)
                    .or(wrapper -> wrapper.like(Blog::getTitle, key))
                    .or(wrapper -> wrapper.like(Blog::getLocation, key));
            lambdaQueryWrapper.orderByDesc(Blog::getLiked);
            List<Blog> list = blogService.list(lambdaQueryWrapper);
            if (!"".equals(type) || type != null) {
                List<Blog> collect = list.stream().filter(item -> item.getType().equals(type)).collect(Collectors.toList());
                list.forEach(blog -> {
                    User user = userService.getById(blog.getUserId());
                    if (user != null) {
                        blog.setUsername(user.getUsername());
                        blog.setAvatar(user.getAvatar());
                    } else {
                        blog.setUsername("未知用户");
                        blog.setAvatar("");
                    }
                });
                return R.success(collect);
            } else {
                list.forEach(blog -> {
                    User user = userService.getById(blog.getUserId());
                    if (user != null) {
                        blog.setUsername(user.getUsername());
                        blog.setAvatar(user.getAvatar());
                    } else {
                        blog.setUsername("未知用户");
                        blog.setAvatar("");
                    }
                });
                return R.success(list);
            }
        } else {
            return R.error("请输入搜索内容！");
        }
    }

    @GetMapping("/searStrategychByKey")
    public R searStrategychByKey(String key, String type) {
        if (!"".equals(key)) {
            LambdaQueryWrapper<Blog> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.like(Blog::getContent, key)
                    .or(wrapper -> wrapper.like(Blog::getTitle, key));
            lambdaQueryWrapper.orderByDesc(Blog::getLiked);
            List<Blog> list = blogService.list(lambdaQueryWrapper);
            if (!"".equals(type) || type != null) {
                List<Blog> collect = list.stream().filter(item -> item.getType().equals(type)).collect(Collectors.toList());
                list.forEach(blog -> {
                    User user = userService.getById(blog.getUserId());
                    if (user != null) {
                        blog.setUsername(user.getUsername());
                        blog.setAvatar(user.getAvatar());
                    } else {
                        blog.setUsername("未知用户");
                        blog.setAvatar("");
                    }
                    List<String> imgSrc = this.getImgSrc(blog.getContent());
                    if (!imgSrc.isEmpty()) {
                        blog.setImages(imgSrc.get(0));
                    } else {
                        blog.setImages("https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/6b9c6dab-7048-4580-b7a8-a96ea99740c5.png");
                    }
                });
                return R.success(collect);
            } else {
                list.forEach(blog -> {
                    User user = userService.getById(blog.getUserId());
                    if (user != null) {
                        blog.setUsername(user.getUsername());
                        blog.setAvatar(user.getAvatar());
                    } else {
                        blog.setUsername("未知用户");
                        blog.setAvatar("");
                    }
                });
                return R.success(list);
            }
        } else {
            return R.error("请输入搜索内容！");
        }
    }

    @GetMapping("/getStrategy")
    public R getStrategy() {
        String type = "攻略";
        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Blog::getType,type);
        queryWrapper.orderByDesc(Blog::getLiked);
        IPage<Blog> page = new Page<>(1, 3);
        if (!"".equals(type)) {
            IPage<Blog> page1 = blogService.page(page, queryWrapper);
            List<Blog> list = page1.getRecords();
            if (!"".equals(type) || type != null) {
                List<Blog> collect = list.stream().filter(item -> item.getType().equals(type)).collect(Collectors.toList());
                list.forEach(blog -> {
                    User user = userService.getById(blog.getUserId());
                    if (user != null) {
                        blog.setUsername(user.getUsername());
                        blog.setAvatar(user.getAvatar());
                    } else {
                        blog.setUsername("未知用户");
                        blog.setAvatar("");
                    }
                    List<String> imgSrc = this.getImgSrc(blog.getContent());
                    if (!imgSrc.isEmpty()) {
                        blog.setImages(imgSrc.get(0));
                    } else {
                        blog.setImages("https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/6b9c6dab-7048-4580-b7a8-a96ea99740c5.png");
                    }
                });
                return R.success(collect);
            } else {
                list.forEach(blog -> {
                    User user = userService.getById(blog.getUserId());
                    if (user != null) {
                        blog.setUsername(user.getUsername());
                        blog.setAvatar(user.getAvatar());
                    } else {
                        blog.setUsername("未知用户");
                        blog.setAvatar("");
                    }
                });
                return R.success(list);
            }
        } else {
            return R.error("请输入搜索内容！");
        }
    }

    @GetMapping("/getStrategyList")
    public R getStrategyList() {
        String type = "攻略";
        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Blog::getType,type);
        queryWrapper.orderByDesc(Blog::getCreateTime);
        if (!"".equals(type)) {
            List<Blog> list = blogService.list(queryWrapper);
            if (!"".equals(type) || type != null) {
                List<Blog> collect = list.stream().filter(item -> item.getType().equals(type)).collect(Collectors.toList());
                list.forEach(blog -> {
                    User user = userService.getById(blog.getUserId());
                    if (user != null) {
                        blog.setUsername(user.getUsername());
                        blog.setAvatar(user.getAvatar());
                    } else {
                        blog.setUsername("未知用户");
                        blog.setAvatar("");
                    }
                    List<String> imgSrc = this.getImgSrc(blog.getContent());
                    if (!imgSrc.isEmpty()) {
                        blog.setImages(imgSrc.get(0));
                    } else {
                        blog.setImages("https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/6b9c6dab-7048-4580-b7a8-a96ea99740c5.png");
                    }
                });
                return R.success(collect);
            } else {
                list.forEach(blog -> {
                    User user = userService.getById(blog.getUserId());
                    if (user != null) {
                        blog.setUsername(user.getUsername());
                        blog.setAvatar(user.getAvatar());
                    } else {
                        blog.setUsername("未知用户");
                        blog.setAvatar("");
                    }
                });
                return R.success(list);
            }
        } else {
            return R.error("请输入搜索内容！");
        }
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

    @GetMapping("/getAll")
    public R getAll(String key) {
        if (!"".equals(key)) {
            LambdaQueryWrapper<Blog> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.like(Blog::getContent, key)
                    .or(wrapper -> wrapper.like(Blog::getTitle, key))
                    .or(wrapper -> wrapper.like(Blog::getLocation, key));
//                    .or(wrapper -> wrapper.like(Blog::getTag, key));
            lambdaQueryWrapper.orderByDesc(Blog::getLiked);
            List<Blog> list = blogService.list(lambdaQueryWrapper);
            list.forEach(blog -> {
                User user = userService.getById(blog.getUserId());
                if (user != null) {
                    blog.setUsername(user.getUsername());
                    blog.setAvatar(user.getAvatar());
                }
            });
            return R.success(list);
        } else {
            return R.error("请输入搜索内容！");
        }
    }

    @GetMapping("/searchUser")
    public R searchUser(String key) {
        if (!"".equals(key)) {
            LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.like(User::getUsername, key);
            List<User> list = userService.list(lambdaQueryWrapper);
            list.forEach(user -> {
                UserInfo userInfo = userInfoService.getById(user.getId());
                LambdaQueryWrapper<Follow> followQueryWrapper = new LambdaQueryWrapper<>();
                followQueryWrapper.eq(Follow::getFollowUserId, user.getId());
                Long fans = followService.count(followQueryWrapper); //有多少粉丝
                LambdaQueryWrapper<Follow> followCountLambda = new LambdaQueryWrapper<>();
                followCountLambda.eq(Follow::getUserId, user.getId());
                Long follow = followService.count(followCountLambda); //关注多少人
                user.setLevel(userInfo.getLevel());
                user.setFans(fans);
                user.setFollow(follow);
            });
            return R.success(list);
        } else {
            return R.error("请输入搜索内容！");
        }
    }

    @GetMapping("/getSuggestion")
    public R getSuggestion(String key) {
        if (!"".equals(key)) {
            LambdaQueryWrapper<Blog> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.like(Blog::getLocation, key)
                    .or(wrapper -> wrapper.like(Blog::getTag, key));
            lambdaQueryWrapper.orderByDesc(Blog::getLiked);
            List<Blog> list = blogService.list(lambdaQueryWrapper).stream().distinct().collect(Collectors.toList());
            return R.success(list);
        } else {
            return R.error("请输入搜索内容！");
        }
    }
}
