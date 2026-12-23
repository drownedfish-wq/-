package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.GroupChat;
import com.cxx.entity.R;
import com.cxx.entity.User;
import com.cxx.entity.UserGroup;
import com.cxx.mapper.GroupChatMapper;
import com.cxx.mapper.UserGroupMapper;
import com.cxx.mapper.UserMapper;
import com.cxx.service.GroupChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * &#064;Title:  GroupChatServiceImpl
 * &#064;Author  cxx
 * &#064;Package  com.cxx.service.impl
 * &#064;Date  2024/4/2 19:10
 * &#064;description:
 */
@Service
public class GroupChatServiceImpl extends ServiceImpl<GroupChatMapper, GroupChat> implements GroupChatService {
    @Autowired
    private UserGroupMapper userGroupMapper;
    @Autowired
    private UserMapper userMapper;

    //获取用户加入的群聊
    @Override
    public R getGroupChatInfo(Long userId) {
        LambdaQueryWrapper<UserGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserGroup::getUserId, userId);
        List<UserGroup> userGroups = userGroupMapper.selectList(queryWrapper);
        List<String> list = userGroups.stream()
                .map(UserGroup::getGroupId)
                .collect(Collectors.toList());
        return R.success(list);
    }

    //获取群聊详情
    @Override
    public R getMyGroupChat(Long userId) {
        LambdaQueryWrapper<UserGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserGroup::getUserId, userId);
        List<UserGroup> userGroups = userGroupMapper.selectList(queryWrapper);
        List<String> list = userGroups.stream()
                .map(UserGroup::getGroupId)
                .collect(Collectors.toList());
        List<GroupChat> groupChats = new ArrayList<>();
        list.forEach(item -> {
            GroupChat groupChat = baseMapper
                    .selectOne(new LambdaQueryWrapper<GroupChat>().eq(GroupChat::getId, item));
            List<String> userIdList = new ArrayList<>();
            if (!Objects.isNull(groupChat)) {
                LambdaQueryWrapper<UserGroup> userGroupLambdaQueryWrapper = new LambdaQueryWrapper<>();
                userGroupLambdaQueryWrapper.eq(UserGroup::getGroupId, groupChat.getId());
                List<UserGroup> joinedUserGroups = userGroupMapper.selectList(userGroupLambdaQueryWrapper);
                List<Long> collect = joinedUserGroups.stream().map(UserGroup::getUserId).collect(Collectors.toList());
                collect.forEach(id -> userIdList.add(id.toString()));
                groupChat.setUserList(userIdList);
                groupChats.add(groupChat);
            }
        });
        return R.success(groupChats);
    }


    //获取群聊内的用户信息
    @Override
    public R getGroupChatUserInfo(String chatId) {
        LambdaQueryWrapper<UserGroup> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserGroup::getGroupId, chatId);
        List<UserGroup> userGroups = userGroupMapper.selectList(queryWrapper);
        List<Long> userIds = userGroups.stream().map(UserGroup::getUserId).collect(Collectors.toList());
        List<User> users = userMapper.selectBatchIds(userIds);
        return R.success(users);
    }
}
