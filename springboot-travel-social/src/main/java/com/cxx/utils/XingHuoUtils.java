package com.cxx.utils;

import io.github.briqt.spark4j.SparkClient;
import io.github.briqt.spark4j.constant.SparkApiVersion;
import io.github.briqt.spark4j.model.SparkMessage;
import io.github.briqt.spark4j.model.SparkSyncChatResponse;
import io.github.briqt.spark4j.model.request.SparkRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * &#064;Title:  XingHuoUtils
 * &#064;Author  cxx
 * &#064;Package  com.cxx.utils
 * &#064;Date  2024/3/22 14:54
 * &#064;description:
 */
@Component
@Slf4j
public class XingHuoUtils {
    @Resource
    private SparkClient sparkClient;

    public String sengMsg(String content) {
        // 创建一个消息列表
        List<SparkMessage> messages = new ArrayList<>();
        // 向消息列表中添加系统消息
        messages.add(SparkMessage.systemContent(""));
        // 向消息列表中添加用户消息
        messages.add(SparkMessage.userContent(content));

        // 创建一个Spark请求对象
        SparkRequest sparkRequest = SparkRequest.builder()
                // 设置消息列表
                .messages(messages)
                // 设置最大令牌数
                .maxTokens(2048)
                // 设置温度参数
                .temperature(0.2)
                // 设置API版本（对应 /v4.0/chat 接口）
                .apiVersion(SparkApiVersion.V4_0)
                .build();

        // 调用sparkClient的chatSync方法，获取聊天响应
        SparkSyncChatResponse chatResponse = sparkClient.chatSync(sparkRequest);

        // 获取聊天响应的内容
        String responseContent = chatResponse.getContent();

        // 打印返回的结果
        log.info("返回的结果{}", responseContent);

        // 返回响应内容
        return responseContent;
    }

}
