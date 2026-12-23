package com.cxx.service.impl;

import cn.hutool.core.util.BooleanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.dto.UserDTO;
import com.cxx.entity.*;
import com.cxx.mapper.BlogMapper;
import com.cxx.mapper.CreditsMapper;
import com.cxx.mapper.HistMapper;
import com.cxx.mapper.UserLikeBlogMapper;
import com.cxx.service.BlogService;
import com.cxx.service.SensitiveWordService;
import com.cxx.service.UserInfoService;
import com.cxx.service.UserService;
import com.cxx.utils.SensitiveWordUtils;
import com.cxx.utils.UserHolder;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 游记表 服务实现类
 * </p>
 *
 * @author cxx
 * @since 2023-07-26
 */
@Service
public class BlogServiceImpl extends ServiceImpl<BlogMapper, Blog> implements BlogService {
    @Resource
    private BlogMapper blogMapper;
    @Resource
    private UserService userService;
    @Resource
    private UserLikeBlogMapper userLikeBlogMapper;
    @Resource
    private CreditsMapper creditsMapper;
    @Resource
    private SensitiveWordService sensitiveWordService;
    @Resource
    private UserInfoService userInfoService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private HistMapper histMapper;

    @Override
    public R queryBlogById(Long id) {
        //1.查询游记
        Blog blog = blogMapper.selectOne(new QueryWrapper<Blog>().eq("id", id).eq("status", true));
        if (blog == null) {
            return R.error("游记不存在！");
        }
        //2.查询用户
        Long userId = blog.getUserId();
        User user = userService.getById(userId);
        blog.setUsername(user.getUsername());
        blog.setAvatar(user.getAvatar());
        //查询blog是否被点赞过
        try {
            String key = "blog:liked:" + id;
            Boolean isMember = stringRedisTemplate.opsForSet().isMember(key, UserHolder.getUser().getId().toString());
            blog.setIsLike(BooleanUtil.isTrue(isMember));
            return R.success(blog);
        } catch (Exception e) {
            blog.setIsLike(false);
            return R.success(blog);
        }
    }

    @Override
    @Transactional
    public R likeBlog(Long id) {
        //1.获取当前登录用户
        Long userId = UserHolder.getUser().getId();
        //2.判断登录用户是否已经点赞过
        String key = "blog:liked:" + id;
        Boolean isMember = stringRedisTemplate.opsForSet().isMember(key, userId.toString());
        if (BooleanUtil.isFalse(isMember)) {
            //3.如果未点赞，可以点赞
            //3.1数据库点赞数加1
            boolean isSuccess = update().setSql("liked = liked + 1").eq("id", id).update();
            //3.2保存用户到redis的set集合
            if (isSuccess) {
                stringRedisTemplate.opsForSet().add(key, userId.toString());
                UserLikeBlog blog = UserLikeBlog.builder().userId(userId).blogId(id).build();
                userLikeBlogMapper.insert(blog);
                Map<String,Object> map = new HashMap<>(100);
            }
        } else {
            //4.如果已点赞
            //4.1数据库点赞数减1
            boolean isSuccess = update().setSql("liked = liked - 1").eq("id", id).update();
            //4.2把用户从redis的set集合移除
            if (isSuccess) {
                stringRedisTemplate.opsForSet().remove(key, userId.toString());
                userLikeBlogMapper.delete(new LambdaQueryWrapper<UserLikeBlog>()
                        .eq(UserLikeBlog::getUserId, userId)
                        .eq(UserLikeBlog::getBlogId, id));
            }
        }
        return R.success();
    }

    @Override
    @Transactional
    public R queryBrowse(Long blogId, Long id) {
        Blog blog = blogMapper.selectById(blogId);
        try {
            if (id == 0) {
                blog.setBrowse(stringRedisTemplate.opsForValue().increment("blog:browse:" + blogId));
                return R.success(blog);
            }
            LambdaQueryWrapper<Hist> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Hist::getUserId, id);
            queryWrapper.eq(Hist::getBlogId, blogId);
            Hist hists = histMapper.selectOne(queryWrapper);
            if (hists == null) {
                Hist hist = new Hist();
                hist.setUserId(id.intValue());
                hist.setBlogId(blogId.intValue());
                hist.setScore(1.0);
                histMapper.insert(hist);
            } else {
                hists.setScore(hists.getScore() + 1.0);
                histMapper.updateById(hists);
            }
            blog.setBrowse(stringRedisTemplate.opsForValue().increment("blog:browse:" + blogId));
            return R.success(blog);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public R saveBlog(Blog blog) {
        // 获取登录用户
        UserDTO user = UserHolder.getUser();
        if (user == null || user.getId() == null) {
            return R.error("请先登录！");
        }
        if (blog == null) {
            return R.error("发布内容不能为空！");
        }
        if (blog.getTitle() == null || blog.getTitle().trim().isEmpty()) {
            return R.error("标题不能为空！");
        }
        if (blog.getContent() == null || blog.getContent().trim().isEmpty()) {
            return R.error("内容不能为空！");
        }
        if (blog.getTag() == null) {
            blog.setTag("");
        }
        if (blog.getImages() == null) {
            blog.setImages("");
        }
        if (blog.getMusicUrl() == null) {
            blog.setMusicUrl("");
        }
        if (blog.getLocation() == null) {
            blog.setLocation("");
        }
        if (blog.getType() == null || blog.getType().trim().isEmpty()) {
            blog.setType("游记");
        }
        blog.setUserId(user.getId());
        blog.setStatus(true);
        List<SensitiveWord> sensitiveWords = sensitiveWordService.list();
        SensitiveWordUtils.initKeyWord(sensitiveWords);
        Set<String> sensitiveTitle = sensitiveWordService.sensitiveWordFiltering(blog.getTitle());
        Set<String> sensitiveContent = sensitiveWordService.sensitiveWordFiltering(blog.getContent());
        Set<String> sensitiveTag = sensitiveWordService.sensitiveWordFiltering(blog.getTag());
        if (!sensitiveContent.isEmpty()) {
            return R.error("内容包含" + sensitiveContent.stream().collect(Collectors.joining(",")) + "敏感词汇，请修改后再提交！");
        }
        if (!sensitiveTitle.isEmpty()) {
            return R.error("标题包含" + sensitiveTitle.stream().collect(Collectors.joining(",")) + "敏感词汇，请修改后再提交！");
        }
        if (!sensitiveTag.isEmpty()) {
            return R.error("标签包含" + sensitiveTag.stream().collect(Collectors.joining(",")) + "敏感词汇，请修改后再提交！");
        }
        // 保存游记
        blogMapper.insert(blog);
        userInfoService.update().setSql("credits = credits + 10").eq("user_id", user.getId()).update();
        if ("游记".equals(blog.getType())) {
            Credits credit = Credits.builder().name("发布游记").color("blue--dark").integral("+10").userId(user.getId()).build();
            creditsMapper.insert(credit);
        } else {
            Credits credit = Credits.builder().name("发布攻略").color("blue--dark").integral("+10").userId(user.getId()).build();
            creditsMapper.insert(credit);
        }
        return R.success(blog);
    }

    @Override
    public R getUserLikeBlog() {
        try {
            Long userId = UserHolder.getUser().getId();
            LambdaQueryWrapper<UserLikeBlog> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(UserLikeBlog::getUserId, userId).orderByDesc(UserLikeBlog::getCreateTime);
            List<UserLikeBlog> userLikeBlogs = userLikeBlogMapper.selectList(queryWrapper);
            List<Long> blogIds = userLikeBlogs.stream().map(UserLikeBlog::getBlogId).collect(Collectors.toList());
            if (blogIds.size() > 0) {
                List<Blog> blogs = baseMapper.selectBatchIds(blogIds);
                blogs.forEach(item -> {
                    User user = userService.getById(item.getUserId());
                    item.setAvatar(user.getAvatar());
                    item.setUsername(user.getUsername());
                });
                List<Blog> blogList = blogs.stream().filter(item -> !item.getType().equals("攻略")).collect(Collectors.toList());
                return R.success(blogList);
            }
            return R.success();
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("请先登录！");
        }
    }

    @Override
    public List<Map<String, Object>> searchForRag(List<String> keywords, int minLiked, int limit) {
        if (keywords == null || keywords.isEmpty() || limit <= 0) {
            return Collections.emptyList();
        }

        // 1. 多关键词召回：放大候选池，把排序权交给下一步的相关性打分
        int candidateLimit = Math.max(limit * 5, 20);
        Map<Long, Blog> candidateMap = new LinkedHashMap<>();
        for (String kw : keywords) {
            if (kw == null || kw.trim().isEmpty()) continue;
            List<Blog> hits = blogMapper.searchByKeyword(kw.trim(), minLiked, candidateLimit);
            if (hits == null) continue;
            for (Blog b : hits) {
                if (b.getId() != null && !candidateMap.containsKey(b.getId())) {
                    candidateMap.put(b.getId(), b);
                }
            }
        }
        if (candidateMap.isEmpty()) {
            return Collections.emptyList();
        }

        // 2. 相关性打分：命中字段不同，信息量差很多。
        //    标题就是整篇游记的主题，权重最高；标签是作者自己提炼的关键词，次之；
        //    地点能证明「这条经验确实属于该目的地」；正文命中只说明提到了该词，权重最低。
        Map<Long, Double> scoreMap = new HashMap<>();
        Map<Long, Set<String>> fieldMap = new HashMap<>();
        for (Map.Entry<Long, Blog> entry : candidateMap.entrySet()) {
            Blog blog = entry.getValue();
            double score = 0.0;
            Set<String> matchedFields = new LinkedHashSet<>();
            for (String kw : keywords) {
                if (kw == null) continue;
                String k = kw.trim();
                if (k.isEmpty()) continue;
                if (containsText(blog.getTitle(), k)) {
                    score += 3.0;
                    matchedFields.add("title");
                }
                if (containsText(blog.getTag(), k)) {
                    score += 2.5;
                    matchedFields.add("tag");
                }
                if (containsText(blog.getLocation(), k)) {
                    score += 2.0;
                    matchedFields.add("location");
                }
                if (containsText(blog.getContent(), k)) {
                    score += 1.0;
                    matchedFields.add("content");
                }
            }
            // 点赞数只作微弱热度修正（上限 100 赞 = 2 分），不能盖过相关性
            Integer liked = blog.getLiked();
            if (liked != null && liked > 0) {
                score += Math.min(liked, 100) * 0.02;
            }
            scoreMap.put(entry.getKey(), score);
            fieldMap.put(entry.getKey(), matchedFields);
        }

        // 3. 重排：相关性优先，同分再比点赞
        List<Blog> ranked = new ArrayList<>(candidateMap.values());
        ranked.sort((a, b) -> {
            int cmp = Double.compare(
                    scoreMap.getOrDefault(b.getId(), 0.0),
                    scoreMap.getOrDefault(a.getId(), 0.0));
            if (cmp != 0) return cmp;
            int likedA = a.getLiked() == null ? 0 : a.getLiked();
            int likedB = b.getLiked() == null ? 0 : b.getLiked();
            return Integer.compare(likedB, likedA);
        });
        List<Blog> topHits = ranked.size() > limit ? ranked.subList(0, limit) : ranked;

        // 构建返回结果，包含摘要（正文前300字）和作者名
        List<Map<String, Object>> result = new ArrayList<>();
        for (Blog blog : topHits) {
            // 营销软文二次过滤（Java 层兜底，防止 SQL 层漏网）
            if (isMarketingSoftAd(blog)) {
                continue;
            }
            // 获取作者名称
            String authorName = "匿名用户";
            try {
                User author = userService.getById(blog.getUserId());
                if (author != null && author.getUsername() != null) {
                    authorName = author.getUsername();
                }
            } catch (Exception ignored) {}

            // 摘要：取正文前300字，不截断句子
            String excerpt = "";
            String content = blog.getContent();
            if (content != null && !content.isEmpty()) {
                // 去除 HTML 标签
                content = content.replaceAll("<[^>]+>", "");
                if (content.length() > 300) {
                    // 在300字内尽量截到句号处
                    int cutAt = 300;
                    for (int i = 299; i >= 200; i--) {
                        char c = content.charAt(i);
                        if (c == '。' || c == '!' || c == '?' || c == '！' || c == '？') {
                            cutAt = i + 1;
                            break;
                        }
                    }
                    excerpt = content.substring(0, cutAt);
                } else {
                    excerpt = content;
                }
            }

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("blogId", blog.getId());
            item.put("title", blog.getTitle() != null ? blog.getTitle() : "");
            item.put("authorName", authorName);
            item.put("location", blog.getLocation() != null ? blog.getLocation() : "");
            item.put("liked", blog.getLiked() != null ? blog.getLiked() : 0);
            // 相关性分数与命中字段，便于排查召回质量、也让模型知道这条为何相关
            item.put("relevance", Math.round(scoreMap.getOrDefault(blog.getId(), 0.0) * 10) / 10.0);
            item.put("matchedFields", fieldMap.getOrDefault(blog.getId(), Collections.emptySet()));
            item.put("excerpt", excerpt);
            result.add(item);
        }
        return result;
    }

    /**
     * 判断文本是否包含关键词（空值安全，供 RAG 相关性打分使用）。
     */
    private boolean containsText(String text, String keyword) {
        if (text == null || text.isEmpty() || keyword == null || keyword.isEmpty()) {
            return false;
        }
        return text.contains(keyword);
    }

    /**
     * 营销软文识别：判断游记是否为「导游推荐/包车拼车推广/联系方式」类推广软文。
     * 软文会污染 RAG 回答，在检索结果层直接过滤掉。
     *
     * 注意：必须用「推广语境」完整词组（如「当地导游」「导游推荐」），
     * 不能用单个名词「导游」「包车」，否则会误伤「避坑提醒」类内容（如"别信野导游"）。
     *
     * @param blog 游记实体
     * @return true = 是软文，应过滤
     */
    private boolean isMarketingSoftAd(Blog blog) {
        if (blog == null) return true;
        String content = blog.getContent();
        String title = blog.getTitle();
        String text = (title != null ? title : "") + " " + (content != null ? content : "");
        if (text.trim().isEmpty()) return false;

        // 营销软文特征词组（「推广语境」，命中任意一个即判定为软文）
        String[] softAdKeywords = {
                "当地导游", "导游推荐", "介绍导游", "地陪", "当地向导",
                "免费规划", "安排行程", "VIP购票", "纯玩团",
                "包车服务", "拼车服务",
                "加微信", "加V", "私信我", "微信咨询",
                "私人定制", "一对一服务"
        };
        for (String kw : softAdKeywords) {
            if (text.contains(kw)) {
                return true;
            }
        }
        return false;
    }
}
