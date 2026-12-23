package com.cxx.service;

import com.cxx.entity.Follow;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.R;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author cxx
 * @since 2023-07-30
 */
public interface FollowService extends IService<Follow> {

    R follow(Long followUserId, Boolean isFollow);

    R isFollow(Long followUserId);

    R followCommons(Long userId);

    R getFriendCircle();

    R cancelFollow(Long followUserId);
}
