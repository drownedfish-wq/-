package com.cxx.controller;

import com.cxx.entity.R;
import com.cxx.service.TripContextService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 行程上下文聚合接口
 * 一次调用获取天气 + 节假日 + AI 摘要文本，供前端 sendMsg 注入 systemPrompt
 */
@RestController
@RequestMapping("/trip")
@RequiredArgsConstructor
@Api(tags = "行程上下文服务")
public class TripContextController {

    private final TripContextService tripContextService;

    /**
     * 获取出行上下文（天气 + 节假日 + AI 摘要）
     *
     * @param city      城市名称
     * @param startDate 出行开始日期，格式 yyyy-MM-dd
     * @param days      行程天数，默认 3
     */
    @GetMapping("/context")
    @ApiOperation("获取出行上下文（天气+节假日+AI摘要）")
    public R getTripContext(
            @ApiParam("城市名称") @RequestParam String city,
            @ApiParam("出行开始日期 yyyy-MM-dd") @RequestParam String startDate,
            @ApiParam("行程天数，默认3") @RequestParam(defaultValue = "3") int days) {
        Map<String, Object> data = tripContextService.getTripContext(city, startDate, days);
        return R.success(data);
    }
}
