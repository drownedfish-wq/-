package com.cxx.controller;

import com.cxx.service.WeatherService;
import com.cxx.entity.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 天气控制器
 */
@RestController
@RequestMapping("/api/weather")
@Api(tags = "天气服务")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    /**
     * 获取实时天气
     * @param location 城市名称或城市ID
     * @return 天气数据
     */
    @GetMapping("/realtime")
    @ApiOperation("获取实时天气")
    public R getRealTimeWeather(
            @ApiParam("城市名称或城市ID") @RequestParam String location) {
        Map<String, Object> data = weatherService.getRealTimeWeather(location);
        return R.success(data);
    }

    /**
     * 获取天气预警
     * @param location 城市名称或城市ID
     * @return 预警数据
     */
    @GetMapping("/warning")
    @ApiOperation("获取天气预警")
    public R getWeatherWarning(
            @ApiParam("城市名称或城市ID") @RequestParam String location) {
        Map<String, Object> data = weatherService.getWeatherWarning(location);
        return R.success(data);
    }

    /**
     * 获取未来7天天气预报
     * @param location 城市名称或城市ID
     * @return 预报数据
     */
    @GetMapping("/forecast")
    @ApiOperation("获取未来7天天气预报")
    public R get7DayForecast(
            @ApiParam("城市名称或城市ID") @RequestParam String location) {
        Map<String, Object> data = weatherService.get7DayForecast(location);
        return R.success(data);
    }

    /**
     * 搜索城市
     * @param location 需要查询地区的名称，支持文字、经纬度坐标、LocationID或Adcode
     * @param adm 城市的上级行政区划
     * @param range 搜索范围，国家代码
     * @param number 返回结果的数量
     * @param lang 多语言设置
     * @return 城市搜索结果
     */
    @GetMapping("/search")
    @ApiOperation("搜索城市")
    public R searchCities(
            @ApiParam("需要查询地区的名称，支持文字、经纬度坐标、LocationID或Adcode") @RequestParam String location,
            @ApiParam("城市的上级行政区划") @RequestParam(required = false) String adm,
            @ApiParam("搜索范围，国家代码") @RequestParam(required = false) String range,
            @ApiParam("返回结果的数量") @RequestParam(required = false) Integer number,
            @ApiParam("多语言设置") @RequestParam(required = false) String lang) {
        Map<String, Object> data = weatherService.searchCities(location, adm, range, number, lang);
        return R.success(data);
    }
}
