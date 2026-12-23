package com.cxx.controller;

import com.cxx.entity.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * Agent 语音控制器
 * 入口：/api/agent/voice/*
 *
 *   - text  语音转文字（接收音频文件，返回识别文本）
 *
 * 注意：当前为演示占位实现。真实语音识别需接入讯飞 ASR（xunfei-spark4j 依赖已在 pom，
 * 但尚未接入具体 SDK 调用），可复用 AIController.voice2text 的 TODO 方案。
 */
@Slf4j
@RestController
@RequestMapping("/api/agent/voice")
public class AgentVoiceController {

    /** 语音转文字：POST /api/agent/voice/text（multipart，字段名 audio） */
    @PostMapping("/text")
    public R voiceToText(@RequestParam("audio") MultipartFile audio) {
        try {
            if (audio == null || audio.isEmpty()) {
                return R.error("音频文件不能为空");
            }
            log.info("收到语音识别请求，文件大小: {} bytes, 类型: {}",
                    audio.getSize(), audio.getContentType());

            // TODO: 接入讯飞语音识别 SDK（xunfei-spark4j）。
            // 当前为降级占位，返回提示文本。
            String text = "您好，请问有什么旅行问题需要帮助？";

            Map<String, Object> data = new HashMap<>();
            data.put("text", text);
            data.put("message", "语音识别成功（演示模式，需接入讯飞 ASR）");
            return R.success(data);
        } catch (Exception e) {
            log.error("语音识别失败", e);
            return R.error("语音识别失败：" + e.getMessage());
        }
    }
}
