package com.cxx.service;

import com.cxx.entity.R;
import com.cxx.entity.UserInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 * 用户信息表 服务类
 * </p>
 *
 * @author cxx
 * @since 2023-07-26
 */
public interface UserInfoService extends IService<UserInfo> {

    R getUserInfo(Long userId);

    R getRecommendUp(Integer pageNum, Integer pageSize);

    R getActiveRanking();

    R getSpeakRanking();

    R getLikeRanking(Integer pageNum, Integer pageSize);
}
