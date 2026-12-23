package com.cxx.controller;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.cxx.dto.LoginFormDTO;
import com.cxx.dto.UpdateAvatarDTO;
import com.cxx.dto.UpdatePasswordDTO;
import com.cxx.dto.UpdateUsernameDTO;
import com.cxx.entity.R;
import com.cxx.service.UserService;
import com.cxx.utils.RedisConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 * 用户表 前端控制器
 * </p>
 *
 * @author cxx
 * @since 2024-07-26
 */
@RestController
@RequestMapping("/user")
@Slf4j
public class UserController {
    @Resource
    private UserService userService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    /**
     * 发送邮箱验证码
     */
    @PostMapping("/sendMsg")
    public R sendMsg(@RequestBody LoginFormDTO loginFormDTO, HttpServletRequest request) {
        log.info("用户获取验证码");
        String email = loginFormDTO.getEmail();
        // 修复邮箱格式问题：去除重复的 @qq.com
        if (StrUtil.isNotEmpty(email) && email.contains("@qq.com@qq.com")) {
            email = email.replace("@qq.com@qq.com", "@qq.com");
        }
        String protectKey = null;
        if (StrUtil.isNotEmpty(email)) {
            protectKey = RedisConstants.LOGIN_CODE_KEY_IP + this.getCurrentIp(request);
            if (Boolean.FALSE.equals(stringRedisTemplate.hasKey(protectKey))) {
                stringRedisTemplate.opsForValue().increment(protectKey);
                stringRedisTemplate.expire(protectKey, RedisConstants.EMAIL_PROTECT_CODE, TimeUnit.MINUTES);
            } else {
                stringRedisTemplate.opsForValue().increment(protectKey);
            }
            if (Integer.parseInt((Objects.requireNonNull(stringRedisTemplate.opsForValue().get(protectKey)))) > 5) {
                String emailCodeIpLockKey = "email:code:lock:" + this.getCurrentIp(request);
                stringRedisTemplate.opsForValue().set(emailCodeIpLockKey, emailCodeIpLockKey, 12L, TimeUnit.MINUTES);
                return R.error("检测到有恶意访问行为,已被系统限制12小时不能访问！");
            }
            if (!Boolean.TRUE.equals(stringRedisTemplate.hasKey(RedisConstants.LOGIN_CODE_KEY + email))) {
                String subject = "登录验证码";  //标题
                String code = RandomUtil.randomNumbers(6);
                String context = "欢迎使用旅游攻略社交小程序，登录验证码为: " + code + ",五分钟内有效，请妥善保管!"; //内容
                log.info("登录验证码:code={}", code);
                userService.sendMsg(email, subject, context);
                stringRedisTemplate.opsForValue().set(RedisConstants.LOGIN_CODE_KEY + email,
                        code, RedisConstants.LOGIN_CODE_TTL, TimeUnit.MINUTES);
                return R.success("验证码已发送成功,请及时查看QQ邮箱!");
            }
        }
        Long time = stringRedisTemplate.getExpire(RedisConstants.LOGIN_CODE_KEY + email, TimeUnit.SECONDS);
        if (protectKey != null) {
            stringRedisTemplate.opsForValue().decrement(protectKey);
        }
        return R.error("验证码获取失败,请避免重复获取,还剩：" + time + "秒可重新获取！");
    }


    @PostMapping("/login")
    public R userLogin(@RequestBody LoginFormDTO loginFormDTO) throws IOException {
        log.info("用户开始邮箱快捷登录");
        return userService.login(loginFormDTO);
    }

    @PostMapping("/login/email")
    public R userLoginWithEmail(@RequestBody LoginFormDTO loginFormDTO) {
        log.info("用户开始账号登录");
        return userService.loginWithEmail(loginFormDTO);
    }

    public String getCurrentIp(HttpServletRequest request) {
        return request.getRemoteAddr();
    }

    @GetMapping("/queryUserById")
    public R queryUserById(Long userId) {
        return R.success(userService.getById(userId));
    }

    @GetMapping("/getTotalUserCount")
    public R getTotalUserCount() {
        return userService.getTotalUserCount();
    }

    @PutMapping("/updateUsername")
    @Transactional
    public R updateUsername(@RequestBody UpdateUsernameDTO updateUsernameDTO) {
        return userService.updateUsername(updateUsernameDTO.getUsername(), updateUsernameDTO.getUserId());
    }

    @PutMapping("/updatePassword")
    @Transactional
    public R updatePassword(@RequestBody UpdatePasswordDTO updatePasswordDTO){
        return userService.updatePassword(updatePasswordDTO.getEmail()
                ,updatePasswordDTO.getPassword(),updatePasswordDTO.getNewPassword());
    }

    @PutMapping("/updateAvatar")
    public R updateAvatar(@RequestBody UpdateAvatarDTO updateAvatarDTO){
         return  userService.updateAvatar(updateAvatarDTO.getAvatar(),updateAvatarDTO.getUserId());
    }

    public static void main(String[] args) {
        String a="1";
        String[] split = a.split(",");
        for (int i = 0; i < split.length; i++) {
            System.out.println(split[i]);
        }
    }
}

