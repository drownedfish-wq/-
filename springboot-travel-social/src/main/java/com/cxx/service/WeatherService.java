package com.cxx.service;

import java.util.Map;

/**
 * 天气服务接口
 */
public interface WeatherService {

    /**
     * 获取实时天气
     * @param location 城市名称或城市ID
     * @return 天气数据
     */
    Map<String, Object> getRealTimeWeather(String location);

    /**
     * 获取天气预警
     * @param location 城市名称或城市ID
     * @return 预警数据
     */
    Map<String, Object> getWeatherWarning(String location);

    /**
     * 获取未来7天天气预报
     * @param location 城市名称或城市ID
     * @return 预报数据
     */
    Map<String, Object> get7DayForecast(String location);
    
    /**
     * 搜索城市
     * @param location 需要查询地区的名称，支持文字、经纬度坐标、LocationID或Adcode
     * @param adm 城市的上级行政区划
     * @param range 搜索范围，国家代码
     * @param number 返回结果的数量
     * @param lang 多语言设置
     * @return 城市搜索结果
     */
    Map<String, Object> searchCities(String location, String adm, String range, Integer number, String lang);
}
