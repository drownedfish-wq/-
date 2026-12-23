package com.cxx.service;

import com.cxx.dto.LoginFormDTO;
import com.cxx.entity.R;
import com.cxx.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

import java.io.IOException;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author cxx
 * @since 2023-07-26
 */
public interface UserService extends IService<User> {

    R login(LoginFormDTO loginFormDTO) throws IOException;

    void sendMsg(String to,String subject,String context);

    R loginWithEmail(LoginFormDTO loginFormDTO);

    R getInfo(Long userId);

    R getTotalUserCount();

    R updateUsername(String username, Long userId);

    R updatePassword(String email, String password, String newPassword);

    R updateAvatar(String avatar, Long userId);
}
