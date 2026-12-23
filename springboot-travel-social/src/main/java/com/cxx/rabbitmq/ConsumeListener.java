package com.cxx.rabbitmq;

import com.cxx.dto.ActivityMqDTO;
import com.cxx.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ConsumeListener {

    @Autowired
    private UserService userService;

    @RabbitListener(queues = "remove.queue")
    public void removeMessage(ActivityMqDTO activityMqDTO) {
        userService.sendMsg(activityMqDTO.getTo(),
                activityMqDTO.getSubject(),
                activityMqDTO.getContent());
        log.info("活动移除用户业务执行完成...");
    }

    @RabbitListener(queues = "agree.queue")
    public void agreeMessage(ActivityMqDTO activityMqDTO) {
        userService.sendMsg(activityMqDTO.getTo(),
                activityMqDTO.getSubject(),
                activityMqDTO.getContent());
        log.info("活动同意业务执行完成...");
    }

    @RabbitListener(queues = "refuse.queue")
    public void refuseMessage(ActivityMqDTO activityMqDTO) {
        userService.sendMsg(activityMqDTO.getTo(),
                activityMqDTO.getSubject(),
                activityMqDTO.getContent());
        log.info("活动拒绝业务执行完成...");
    }
}

