package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cxx.entity.Blog;
import com.cxx.entity.Hist;
import com.cxx.entity.R;
import com.cxx.entity.User;
import com.cxx.mapper.HistMapper;
import com.cxx.service.BlogService;
import com.cxx.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * <p>
 * 游记表 前端控制器
 * </p>
 *
 * @author cxx
 * @since 2024-07-26
 */
@RestController
@RequestMapping("/blog")
@Slf4j
@Api("用户游记模块")
public class BlogController {
    @Resource
    private BlogService blogService;
    @Resource
    private UserService userService;

    @Resource
    private HistMapper histMapper;

    @GetMapping("/hot")
    @ApiOperation(value = "获取热门推荐游记", response = Blog.class)
    public R queryHotBlog(@RequestParam Integer pageNum, @RequestParam Integer pageSize) {
        Page<Blog> page = blogService.query()
                .eq("type", "游记")
                .eq("status", true)
                .orderByDesc("liked")
                .page(new Page<>(pageNum, pageSize));
        // 获取当前页数据
        List<Blog> records = page.getRecords();
        // 查询用户
        records.forEach(blog -> {
            Long userId = blog.getUserId();
            User user = userService.getById(userId);
            if (user != null) {
                blog.setUsername(user.getUsername());
                blog.setAvatar(user.getAvatar());
            } else {
                blog.setUsername("未知用户");
                blog.setAvatar("");
            }
        });
        return R.success(records);
    }

    @GetMapping("/queryBlog")
    @ApiOperation(value = "获取全部游记", response = Blog.class)
    public R queryBlog(@RequestParam Integer pageNum, @RequestParam Integer pageSize) {
        Page<Blog> page = blogService.query()
                .eq("type", "游记")
                .eq("status", true)
                .orderByDesc("create_time")
                .page(new Page<>(pageNum, pageSize));
        // 获取当前页数据
        List<Blog> records = page.getRecords();
        // 查询用户
        records.forEach(blog -> {
            Long userId = blog.getUserId();
            User user = userService.getById(userId);
            if (user != null) {
                blog.setUsername(user.getUsername());
                blog.setAvatar(user.getAvatar());
            } else {
                blog.setUsername("未知用户");
                blog.setAvatar("");
            }
        });
        return R.success(records);
    }

    @GetMapping("/getUserLikeBlog")
    @ApiOperation(value = "获取用户点赞的游记", response = Blog.class)
    public R getUserLikeBlog() {
        return blogService.getUserLikeBlog();
    }

    @GetMapping("/getBlogByKey/{key}")
    @ApiOperation(value = "通过关键词搜索游记", response = Blog.class)
    public R getBlogByKey(@PathVariable String key) {
        LambdaQueryWrapper<Blog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Blog::getTag, key);
        queryWrapper.orderByDesc(Blog::getCreateTime);
        List<Blog> records = blogService.list(queryWrapper);
        // 查询用户
        records.forEach(blog -> {
            Long userId = blog.getUserId();
            User user = userService.getById(userId);
            if (user != null) {
                blog.setUsername(user.getUsername());
                blog.setAvatar(user.getAvatar());
            } else {
                blog.setUsername("未知用户");
                blog.setAvatar("");
            }
        });
        return R.success(records);
    }

    @GetMapping("/queryBrowse")
    @ApiOperation("获取游记浏览量")
    public R queryBrowse(@RequestParam Long blogId, @RequestParam Long id) {
        return blogService.queryBrowse(blogId, id);
    }

    @PostMapping("/save")
    @Transactional
    @ApiOperation("用户发布游记")
    public R saveBlog(@RequestBody Blog blog) {
        return blogService.saveBlog(blog);
    }

    @GetMapping("/queryBlogById")
    @ApiOperation(value = "通过ID查询游记", response = Blog.class)
    public R queryBlogById(Long id) {
        return blogService.queryBlogById(id);
    }

    @PutMapping("/like")
    @ApiOperation("点赞游记")
    public R likeBlog(Long id) {
        return blogService.likeBlog(id);
    }

    @GetMapping("/getBlogUserId")
    @ApiOperation("通过游记查询用户ID")
    public R getBlogUserId(@RequestParam Long blogId) {
        return R.success(blogService.getById(blogId));
    }

    @DeleteMapping("/deleteById/{blogId}")
    @ApiOperation("用户删除游记")
    @Transactional
    public R deleteById(@PathVariable Long blogId) {
        blogService.removeById(blogId);
        LambdaQueryWrapper<Hist> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Hist::getBlogId, blogId);
        histMapper.delete(queryWrapper);
        return R.success();
    }

    @GetMapping("/queryById")
    @ApiOperation(value = "用户查询自己所发布的游记", response = Blog.class)
    public R queryById(@RequestParam Integer pageNum, @RequestParam Integer pageSize, @RequestParam Long userId) {
        IPage<Blog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Blog> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Blog::getUserId, userId);
        lambdaQueryWrapper.eq(Blog::getType, "游记");
        lambdaQueryWrapper.eq(Blog::isStatus, true);
        lambdaQueryWrapper.orderByDesc(Blog::getCreateTime);
        IPage<Blog> blogIPage = blogService.page(page, lambdaQueryWrapper);
        List<Blog> records = blogIPage.getRecords();
        long total = blogIPage.getTotal();
        Map<String, Object> map = new HashMap<>();
        map.put("records", records);
        map.put("total", total);
        return R.success(map);
    }

    @GetMapping("/queryStrategyById")
    @ApiOperation(value = "用户查询自己所发布的攻略", response = Blog.class)
    public R queryStrategyById(@RequestParam Long userId) {
        LambdaQueryWrapper<Blog> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Blog::getUserId, userId);
        lambdaQueryWrapper.eq(Blog::getType, "攻略");
        lambdaQueryWrapper.eq(Blog::isStatus, true);
        lambdaQueryWrapper.orderByAsc(Blog::getCreateTime);
        List<Blog> list = blogService.list(lambdaQueryWrapper);
        User user = userService.getById(userId);
        list.forEach(item -> {
            item.setUsername(user.getUsername());
            item.setAvatar(user.getAvatar());
            List<String> imgSrc = this.getImgSrc(item.getContent());
            if (!imgSrc.isEmpty()) {
                item.setImages(imgSrc.get(0));
            } else {
                item.setImages("https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/6b9c6dab-7048-4580-b7a8-a96ea99740c5.png");
            }
        });
        Map<String, Object> map = new HashMap<>();
        map.put("data", list);
        map.put("total", list.size());
        return R.success(map);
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

