package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.service.GroupChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * &#064;Title:  GroupChatController
 * &#064;Author  cxx
 * &#064;Package  com.cxx.controller
 * &#064;Date  2024/4/2 19:08
 * &#064;description:群聊控制器
 */
@RestController
@RequestMapping("/groupChat")
public class GroupChatController {
    @Autowired
    private GroupChatService groupChatService;

    //获取群聊详情
    @GetMapping("/getGroupChatInfo/{userId}")
    public R getGroupChatInfo(@PathVariable Long userId) {
        return groupChatService.getGroupChatInfo(userId);
    }

    //获取用户加入的群聊
    @GetMapping("/getMyGroupChat/{userId}")
    public R getMyGroupChat(@PathVariable Long userId) {
        return groupChatService.getMyGroupChat(userId);
    }

    //获取群聊内的用户信息
    @GetMapping("/getGroupChatUserInfo/{chatId}")
    public R getGroupChatUserInfo(@PathVariable String chatId) {
        return groupChatService.getGroupChatUserInfo(chatId);
    }
}
