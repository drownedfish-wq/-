package com.cxx.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 智谱 AI (Zhipu AI) 配置类
 * @Author cxx
 * @Date 2026/3/14
 */
@Configuration
@ConfigurationProperties(prefix = "zhipu.api")
@Data
public class ZhipuConfig {
    private String key;
    private String baseUrl;
    private String model;
}
