package com.cxx.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.dto.LoginFormDTO;
import com.cxx.dto.UserDTO;
import com.cxx.entity.*;
import com.cxx.mapper.*;
import com.cxx.service.UserService;
import com.cxx.utils.JwtUtil;
import com.cxx.utils.SystemConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.cxx.utils.RedisConstants.LOGIN_CODE_KEY;
import static com.cxx.utils.RedisConstants.LOGIN_USER_KEY;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author cxx
 * @since 2023-07-26
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private UserMapper userMapper;

    @Resource
    private CommentsMapper commentsMapper;

    @Resource
    private VideoMapper videoMapper;

    @Resource
    private UserInfoMapper userInfoMapper;

    @Resource
    private ActivityMapper activityMapper;

    @Resource
    private VideoCommentsMapper videoCommentsMapper;

    @Value("${spring.mail.username}")
    private String from;
    @Resource
    private JavaMailSender mailSender;
    @Resource
    private HistMapper histMapper;
    @Resource
    private BlogMapper blogMapper;

    @Override
    public R login(LoginFormDTO loginForm) throws IOException {
        String cacheCode = stringRedisTemplate.opsForValue().get(LOGIN_CODE_KEY + loginForm.getEmail());
        String code = loginForm.getCode();
        if (cacheCode == null || !cacheCode.equals(code)) {
            return R.error("验证码错误！");
        }
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("email", loginForm.getEmail());
        User user = userMapper.selectOne(queryWrapper);
        if (user != null && !user.getStatus()) {
            return R.error("该用户已被禁用！");
        }
        if (user == null) {
            user = createUserWithEmail(loginForm.getEmail());
        }
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", loginForm.getEmail());
        String token = JwtUtil.GenerateJwt(claims);
        //TODO 将User对象转换为HashMap存储
        UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
        Map<String, Object> userMap = BeanUtil.beanToMap(userDTO, new HashMap<>(),
                CopyOptions.create().setIgnoreNullValue(true)
                        .setFieldValueEditor((fieldName, fieldValue) -> fieldValue.toString()));
        //TODO 存储
        stringRedisTemplate.opsForHash().putAll(LOGIN_USER_KEY + token, userMap);
        //TODO 设置Token有效期
//        stringRedisTemplate.expire(LOGIN_USER_KEY + token, LOGIN_USER_TTL, TimeUnit.MINUTES);
        //TODO 返回token
        Map<String, Object> map = new HashMap<>();
        map.put("token", token);
        map.put("userId", user.getId());
        map.put("username", user.getUsername());
        map.put("avatar", user.getAvatar());
        return R.success(map);
    }

    @Override
    public void sendMsg(String to, String subject, String context) {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(from);
        mailMessage.setTo(to);
        mailMessage.setSubject(subject);
        mailMessage.setText(context);
        mailSender.send(mailMessage);
    }

    @Override
    public R loginWithEmail(LoginFormDTO loginFormDTO) {
        String email = loginFormDTO.getEmail();
        String password = loginFormDTO.getPassword();
        LambdaQueryWrapper<User> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(User::getEmail, email);
        User u = userMapper.selectOne(lambdaQueryWrapper);
        if (u == null) {
            return R.error("亲,该邮箱尚未注册！");
        } else {
            lambdaQueryWrapper.eq(User::getEmail, u.getEmail());
            lambdaQueryWrapper.eq(User::getPassword, password);
            User user = userMapper.selectOne(lambdaQueryWrapper);
            if (user != null) {
                if (!user.getStatus()) {
                    return R.error("该用户已被禁用！");
                }
                Map<String, Object> claims = new HashMap<>();
                claims.put("email", email);
                String token = JwtUtil.GenerateJwt(claims);
                //TODO 将User对象转换为HashMap存储
                UserDTO userDTO = BeanUtil.copyProperties(user, UserDTO.class);
                Map<String, Object> userMap = BeanUtil.beanToMap(userDTO, new HashMap<>(),
                        CopyOptions.create().setIgnoreNullValue(true)
                                .setFieldValueEditor((fieldName, fieldValue) -> fieldValue.toString()));
                //TODO 存储
                stringRedisTemplate.opsForHash().putAll(LOGIN_USER_KEY + token, userMap);
                //TODO 设置Token有效期
//                stringRedisTemplate.expire(LOGIN_USER_KEY + token, LOGIN_USER_TTL, TimeUnit.MINUTES);
                //TODO 返回token
                Map<String, Object> map = new HashMap<>();
                map.put("token", token);
                map.put("userId", user.getId());
                map.put("username", user.getUsername());
                map.put("avatar", user.getAvatar());
                return R.success(map);
            } else {
                return R.error("亲,你输入的密码错误！");
            }
        }
    }

    @Override
    public R getInfo(Long userId) {
        return R.success(userMapper.selectById(userId));
    }


    /**
     * 获取用户总数
     *
     * @return
     */
    @Override
    public R getTotalUserCount() {
        Long count = baseMapper.selectCount(null);
        IPage<User> page = new Page<>(1, 5);
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        IPage<User> pageData = baseMapper.selectPage(page, queryWrapper);
        List<String> list = new ArrayList<>();
        for (User record : pageData.getRecords()) {
            list.add(record.getAvatar());
        }
        Map<String, Object> map = new HashMap<>();
        map.put("total", count);
        map.put("avatar", list);
        return R.success(map);
    }

    @Override
    @Transactional
    public R updateUsername(String username, Long userId) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = baseMapper.selectOne(queryWrapper);
        if (user != null) {
            return R.error("用户名已存在,换一个试试!");
        }
        baseMapper.updateUsername(username, userId);
        LambdaQueryWrapper<Activity> activityQueryWrapper = new LambdaQueryWrapper<>();
        activityQueryWrapper.eq(Activity::getUserId, userId);
        Activity activity = new Activity();
        activity.setUsername(username);
        activityMapper.update(activity, activityQueryWrapper);
        LambdaQueryWrapper<VideoComments> videoCommentsLambdaQueryWrapper = new LambdaQueryWrapper<>();
        videoCommentsLambdaQueryWrapper.eq(VideoComments::getUserId, userId);
        VideoComments videoComments = new VideoComments();
        videoComments.setTarget(username);
        videoCommentsMapper.update(videoComments, videoCommentsLambdaQueryWrapper);
        LambdaQueryWrapper<Comments> commentsLambdaQueryWrapper = new LambdaQueryWrapper<>();
        commentsLambdaQueryWrapper.eq(Comments::getUserId, userId);
        Comments comments = new Comments();
        comments.setTarget(username);
        commentsMapper.update(comments, commentsLambdaQueryWrapper);
        return R.success();
    }

    @Override
    public R updatePassword(String email, String password, String newPassword) {
        int i = baseMapper.updatePassword(email, password, newPassword);
        if (i > 0) {
            return R.success();
        } else {
            return R.error("QQ号码或旧密码错误！");
        }
    }

    @Override
    @Transactional
    public R updateAvatar(String avatar, Long userId) {
        baseMapper.updateAvatar(avatar, userId);
        LambdaQueryWrapper<Activity> activityQueryWrapper = new LambdaQueryWrapper<>();
        activityQueryWrapper.eq(Activity::getUserId, userId);
        Activity activity = new Activity();
        activity.setUserAvatar(avatar);
        activityMapper.update(activity, activityQueryWrapper);
        return R.success();
    }

    private User createUserWithEmail(String email) throws IOException {
//        CloseableHttpClient httpClient = HttpClients.createDefault();
//        String qq = email.substring(0, email.indexOf("@"));
//        String url = "https://api.uomg.com/api/qq.info?qq=" + qq;
//        HttpGet httpGet = new HttpGet(url);
//        CloseableHttpResponse response = httpClient.execute(httpGet);
//        String json = EntityUtils.toString(response.getEntity());
//        String avatar = JSONObject.parseObject(json).getString("qlogo");
        User user = User.builder()
                .email(email)
                .username(SystemConstants.USER_NICK_NAME_PREFIX + RandomUtil.randomString(5))
                .status(true)
                .avatar("https://wangzhenghai-oss.oss-cn-hangzhou.aliyuncs.com/308b2ca5-59a1-4856-a81e-14705290b3bc.png").build();
        userMapper.insert(user);
        UserInfo userInfo = new UserInfo();
        userInfo.setUserId(user.getId());
        userInfoMapper.insert(userInfo);
        Hist hist=new Hist();
        hist.setUserId(user.getId().intValue());
        List<Blog> allBlogs = blogMapper.selectList(new LambdaQueryWrapper<>());
        if (allBlogs != null && !allBlogs.isEmpty()) {
            hist.setBlogId(allBlogs.get(0).getId().intValue());
            hist.setScore(1.0);
            histMapper.insert(hist);
        }
//        response.close();
//        httpClient.close();
        return user;
    }
}
