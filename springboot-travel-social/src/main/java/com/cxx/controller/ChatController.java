package com.cxx.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.cxx.entity.Message;
import com.cxx.service.MessageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/imserver")
@Slf4j
public class ChatController {
    @Autowired
    private MessageService messageService;

    @PostMapping("/webHookImHistory")
    public String webHookImHistory(HttpServletRequest request) {
        final String content = request.getParameter("content");
        log.info("内容为：" + content);
        final List<Message> message = JSONObject.parseArray(JSON.parse(content).toString(),Message.class);
        if (!message.isEmpty()) {
            messageService.saveBatch(message);
            log.info("私信聊天记录入库成功");
            JSONObject json = new JSONObject();
            json.put("code", 200);
            json.put("content", "success");
            return json.toJSONString();
        }
        JSONObject json = new JSONObject();
        json.put("code", 200);
        json.put("content", "success");
        return json.toJSONString();
    }
}
