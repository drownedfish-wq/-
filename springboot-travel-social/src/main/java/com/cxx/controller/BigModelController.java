package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.utils.XingHuoUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * &#064;Title:  BigModelController
 * &#064;Author  cxx
 * &#064;Package  com.cxx.controller
 * &#064;Date  2024/3/22 14:56
 * &#064;description:
 */
@RestController
@RequestMapping("/bigModel")
public class BigModelController {

    @Autowired
    private XingHuoUtils bigModel;
    /**
     * 处理 GET 请求，调用大模型接口进行测试。
     * 该方法接收一个路径变量 text，将其作为消息发送给大模型，并返回大模型的响应。
     *
     * @param text 作为请求参数的文本内容，通过路径变量传递
        // 调用 XingHuoUtils 类的 sengMsg 方法，将 text 作为参数传递，获取大模型的响应
     * @return 调用大模型接口后返回的响应字符串
     */
    @GetMapping("/{text}")
    public String testApi(@PathVariable String text) {
        return bigModel.sengMsg(text);
    }

    /**
     * 处理 POST 请求，调用大模型接口发送消息。
     * 该方法接收一个请求体参数 content，将其作为消息发送给大模型，并返回大模型的响应。
     *
     * @param content 作为请求参数的文本内容，通过请求体传递
     * @return 调用大模型接口后返回的响应，包含 code 和 data 字段
     */
    @PostMapping("/sendMsg")
    public R sendMsg(@RequestBody String content) {
        try {
            String response = bigModel.sengMsg(content);
            return R.success(response);
        } catch (Exception e) {
            return R.error("发送消息失败");
        }
    }
}
