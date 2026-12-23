package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.GroupChat;
import com.cxx.entity.R;

/**
 * &#064;Title:  GroupChatService
 * &#064;Author  cxx
 * &#064;Package  com.cxx.service
 * &#064;Date  2024/4/2 19:10
 * &#064;description:
 */
public interface GroupChatService extends IService<GroupChat> {
    R getGroupChatInfo(Long userId);

    R getMyGroupChat(Long userId);

    R getGroupChatUserInfo(String chatId);
}
