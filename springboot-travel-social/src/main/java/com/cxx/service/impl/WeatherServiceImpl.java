package com.cxx.service.impl;

import com.cxx.service.WeatherService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;
import java.util.zip.GZIPInputStream;

/**
 * 天气服务实现
 */
@Service
public class WeatherServiceImpl implements WeatherService {

    // 和风天气API Key
    @Value("${qweather.api.key:}")
    private String weatherApiKey;

    // 和风天气API基础URL
    private static final String WEATHER_API_BASE_URL = "https://nc76x97upw.re.qweatherapi.com/v7";

    /**
     * 获取实时天气
     * @param location 城市名称或城市ID
     * @return 天气数据
     */
    @Override
    public Map<String, Object> getRealTimeWeather(String location) {
        try {
            // 转换城市名称为城市ID
            String cityId = getCityId(location);
            
            // 构建请求URL
            String url = WEATHER_API_BASE_URL + "/weather/now";
            
            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("key", weatherApiKey);
            params.put("location", cityId);
            
            // 发送GET请求
            String response = sendGetRequest(url, params);
            
            // 解析响应
            JSONObject jsonObject = JSON.parseObject(response);
            return jsonObject.getInnerMap();
        } catch (Exception e) {
            // 处理异常
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("code", "500");
            errorMap.put("msg", "获取天气失败: " + e.getMessage());
            return errorMap;
        }
    }

    /**
     * 获取天气预警
     * @param location 城市名称或城市ID
     * @return 预警数据
     */
    @Override
    public Map<String, Object> getWeatherWarning(String location) {
        try {
            // 转换城市名称为城市ID
            String cityId = getCityId(location);
            
            // 构建请求URL
            String url = WEATHER_API_BASE_URL + "/warning/now";
            
            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("key", weatherApiKey);
            params.put("location", cityId);
            
            // 发送GET请求
            String response = sendGetRequest(url, params);
            
            // 解析响应
            JSONObject jsonObject = JSON.parseObject(response);
            return jsonObject.getInnerMap();
        } catch (Exception e) {
            // 处理异常
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("code", "500");
            errorMap.put("msg", "获取天气预警失败: " + e.getMessage());
            return errorMap;
        }
    }

    /**
     * 获取未来7天天气预报
     * @param location 城市名称或城市ID
     * @return 预报数据
     */
    @Override
    public Map<String, Object> get7DayForecast(String location) {
        try {
            // 转换城市名称为城市ID
            String cityId = getCityId(location);
            
            // 构建请求URL
            String url = WEATHER_API_BASE_URL + "/weather/7d";
            
            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("key", weatherApiKey);
            params.put("location", cityId);
            
            // 发送GET请求
            String response = sendGetRequest(url, params);
            
            // 解析响应
            JSONObject jsonObject = JSON.parseObject(response);
            return jsonObject.getInnerMap();
        } catch (Exception e) {
            // 处理异常
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("code", "500");
            errorMap.put("msg", "获取天气预报失败: " + e.getMessage());
            return errorMap;
        }
    }

    /**
     * 发送GET请求
     * @param url 请求URL
     * @param params 请求参数
     * @return 响应数据
     * @throws Exception 异常
     */
    private String sendGetRequest(String url, Map<String, Object> params) throws Exception {
        // 构建完整URL
        StringBuilder urlBuilder = new StringBuilder(url);
        urlBuilder.append("?");
        
        // 添加参数
        StringJoiner joiner = new StringJoiner("&");
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String key = URLEncoder.encode(entry.getKey(), "UTF-8");
            String value = URLEncoder.encode(entry.getValue().toString(), "UTF-8");
            joiner.add(key + "=" + value);
        }
        urlBuilder.append(joiner.toString());
        
        // 创建URL对象
        URL requestUrl = new URL(urlBuilder.toString());
        
        // 打开连接
        HttpURLConnection connection = (HttpURLConnection) requestUrl.openConnection();
        
        // 设置请求方法
        connection.setRequestMethod("GET");
        
        // 设置请求头
        connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
        connection.setRequestProperty("Accept", "*/*");
        connection.setRequestProperty("Connection", "keep-alive");
        connection.setRequestProperty("Referer", "https://www.qweather.com/");
        connection.setRequestProperty("Origin", "https://www.qweather.com");
        
        // 设置连接超时
        connection.setConnectTimeout(30000);
        connection.setReadTimeout(15000);
        
        // 检查响应码
        int responseCode = connection.getResponseCode();
        
        // 读取响应
        BufferedReader reader;
        InputStream inputStream;
        if (responseCode == HttpURLConnection.HTTP_OK) {
            inputStream = connection.getInputStream();
        } else {
            inputStream = connection.getErrorStream();
        }
        
        // 检查是否是gzip压缩
        String contentEncoding = connection.getContentEncoding();
        if (contentEncoding != null && contentEncoding.equalsIgnoreCase("gzip")) {
            inputStream = new GZIPInputStream(inputStream);
        }
        
        reader = new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
        
        StringBuilder responseBuilder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            responseBuilder.append(line);
        }
        reader.close();
        
        // 关闭连接
        connection.disconnect();
        
        // 检查响应码
        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new Exception("Server returned HTTP response code: " + responseCode + " for URL: " + urlBuilder.toString() + ". Response: " + responseBuilder.toString());
        }
        
        return responseBuilder.toString();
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
    @Override
    public Map<String, Object> searchCities(String location, String adm, String range, Integer number, String lang) {
        try {
            // 构建请求URL
            String url = "https://nc76x97upw.re.qweatherapi.com/geo/v2/city/lookup";
            
            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("key", weatherApiKey);
            params.put("location", location);
            
            // 添加可选参数
            if (adm != null && !adm.isEmpty()) {
                params.put("adm", adm);
            }
            if (range != null && !range.isEmpty()) {
                params.put("range", range);
            }
            if (number != null) {
                params.put("number", number);
            }
            if (lang != null && !lang.isEmpty()) {
                params.put("lang", lang);
            }
            
            // 发送GET请求
            String response = sendGetRequest(url, params);
            System.out.println("城市搜索API响应: " + response);
            
            // 解析响应
            JSONObject jsonObject = JSON.parseObject(response);
            return jsonObject.getInnerMap();
        } catch (Exception e) {
            // 处理异常
            System.out.println("城市搜索API异常: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("code", "500");
            errorMap.put("msg", "搜索城市失败: " + e.getMessage());
            return errorMap;
        }
    }

    /**
     * 获取城市ID
     * @param location 城市名称或城市ID
     * @return 城市ID
     * @throws Exception 异常
     */
    private String getCityId(String location) throws Exception {
        // 检查是否已经是城市ID（数字格式）
        if (location.matches("\\d+")) {
            return location;
        }
        
        // 使用城市搜索API获取城市ID
        Map<String, Object> searchResult = searchCities(location, null, "cn", 1, "zh");
        if (searchResult != null && searchResult.containsKey("location")) {
            Object locationObj = searchResult.get("location");
            if (locationObj instanceof JSONArray) {
                JSONArray locationArray = (JSONArray) locationObj;
                if (!locationArray.isEmpty()) {
                    JSONObject cityObj = locationArray.getJSONObject(0);
                    if (cityObj.containsKey("id")) {
                        return cityObj.getString("id");
                    }
                }
            }
        }
        
        throw new Exception("未找到城市: " + location);
    }
}
