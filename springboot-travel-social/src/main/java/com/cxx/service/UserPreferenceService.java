package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.UserPreference;

/**
 * 用户旅行偏好 Service 接口
 */
public interface UserPreferenceService extends IService<UserPreference> {

    /**
     * 获取用户偏好（优先使用有效快照，过期则重新计算）
     *
     * @param userId  用户ID
     * @param refresh 是否强制刷新
     * @return UserPreference 对象
     */
    UserPreference getPreference(Long userId, boolean refresh);

    /**
     * 重新计算并保存用户偏好快照
     */
    UserPreference calcAndSave(Long userId);

    /**
     * 标记用户偏好快照为待刷新（行为变化时异步调用）
     */
    void markDirty(Long userId);
}
