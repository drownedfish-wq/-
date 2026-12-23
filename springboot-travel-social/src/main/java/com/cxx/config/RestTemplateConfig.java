package com.cxx.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * RestTemplate配置类，注册RestTemplate Bean到Spring容器
 */
@Configuration
public class RestTemplateConfig {

    /**
     * 定义RestTemplate Bean，供项目中注入使用
     * @return RestTemplate实例
     */
    @Bean
    public RestTemplate restTemplate() {
        // 创建并返回RestTemplate实例（可根据需要添加拦截器、超时配置等）
        return new RestTemplate();
    }
}