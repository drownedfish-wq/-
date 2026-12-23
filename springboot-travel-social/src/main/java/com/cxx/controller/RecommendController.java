package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Blog;
import com.cxx.entity.R;
import com.cxx.entity.User;
import com.cxx.mapper.BlogMapper;
import com.cxx.service.BlogService;
import com.cxx.service.RecommendService;
import com.cxx.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * &#064;Title:  RecommendController
 * &#064;Author  cxx
 * &#064;Package  com.cxx.controller
 * &#064;Date  2024/3/25 23:45
 * &#064;description:
 */
@RestController
@RequestMapping("/getRecommend")
public class RecommendController {
    @Resource
    public RecommendService recommendService;
    @Resource
    private UserService userService;
    @Resource
    private BlogMapper blogMapper;
    @Resource
    private BlogService blogService;

    @GetMapping("/recommend/{userId}")
    public R Recommend(@PathVariable int userId) {
        if (String.valueOf(userId).equals("0")) {
            return getRrecommend();
        }
        List<Blog> recommend = recommendService.userCfRecommend(userId);
        if (recommend.size()==0) {
            return getRrecommend();
        }
        return R.success(recommend);
    }

    private R getRrecommend() {
        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Blog::getType, "游记");
        queryWrapper.eq(Blog::getDeleted, 0);
        List<Blog> list = blogMapper.getBlogsRecommend(blogService.list(queryWrapper).size());
        final List<Blog> bolgList = list.stream().filter(item -> item.getDeleted() != 1).collect(Collectors.toList());
        bolgList.forEach(item -> {
            User user = userService.getById(item.getUserId());
            if (user != null) {
                item.setUsername(user.getUsername());
                item.setAvatar(user.getAvatar());
            }
        });
        return R.success(list);
    }

    /**
     * 周边服务推荐聊合接口
     * GET /getRecommend/nearby-services?city=三亚&types=photographer,hotel&limit=3
     */
    @GetMapping("/nearby-services")
    public R nearbyServices(
            @RequestParam(required = false) String city,
            @RequestParam String types,
            @RequestParam(defaultValue = "3") int limit) {
        try {
            java.util.Map<String, Object> data = recommendService.getNearbyServices(city, types, limit);
            return R.success(data);
        } catch (Exception e) {
            return R.error(e.getMessage());
        }
    }
}
