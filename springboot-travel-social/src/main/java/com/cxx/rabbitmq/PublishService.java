package com.cxx.rabbitmq;

import com.cxx.dto.ActivityMqDTO;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PublishService {
    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void removeMsg(ActivityMqDTO activityMqDTO) {
        String queueName = "remove.queue";
        rabbitTemplate.convertAndSend(queueName, activityMqDTO);
    }

    public void agreeMsg(ActivityMqDTO activityMqDTO) {
        String queueName = "agree.queue";
        rabbitTemplate.convertAndSend(queueName, activityMqDTO);
    }

    public void refuseMsg(ActivityMqDTO activityMqDTO) {
        String queueName = "refuse.queue";
        rabbitTemplate.convertAndSend(queueName, activityMqDTO);
    }
}
