package com.cxx.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * &#064;Title:  RabbitMqConfig
 * &#064;Author  cxx
 * &#064;Package  com.cxx.config
 * &#064;Date  2024/6/5 21:08
 * &#064;description:
 */
@Configuration
@Slf4j
public class RabbitMqConfig {
    @Bean
    public Queue removeQueue(){
        return QueueBuilder.durable("remove.queue").build();
    }
    @Bean
    public Queue agreeQueue(){
        return QueueBuilder.durable("agree.queue").build();
    }
    @Bean
    public Queue refuseQueue(){
        return QueueBuilder.durable("refuse.queue").build();
    }
}
