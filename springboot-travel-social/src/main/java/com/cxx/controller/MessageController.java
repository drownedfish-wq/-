package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Message;
import com.cxx.entity.R;
import com.cxx.mapper.MessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
@RestController
@RequestMapping("/message")
//用户聊天记录接口
public class MessageController {
    @Autowired
    private MessageMapper messageMapper;
    @GetMapping("/getHistoryMessage")
    public R getHistoryMessage(@RequestParam("senderId") String senderId,
                               @RequestParam("receiverId") String receiverId) {
        LambdaQueryWrapper<Message> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(Message::getSenderId,senderId).eq(Message::getReceiverId,receiverId);
        final List<Message> messages = messageMapper.selectList(queryWrapper);
        return R.success(messages);
    }
}
