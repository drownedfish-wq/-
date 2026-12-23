package com.cxx.mapper;

import com.cxx.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author cxx
 * @since 2023-07-26
 */
public interface UserMapper extends BaseMapper<User> {
    List<User> getUsers(Long userId);
    void updateUsername(@Param("username") String username,@Param("userId") Long userId);
    void updateAvatar(@Param("avatar") String avatar,@Param("userId") Long userId);
    int updatePassword(@Param("email") String email,@Param("password") String password,@Param("newPassword") String newPassword);
}
