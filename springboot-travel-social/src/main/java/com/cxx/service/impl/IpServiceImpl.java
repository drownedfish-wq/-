package com.cxx.service.impl;

import com.cxx.service.IpService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

/**
 * IP查询服务实现
 */
@Service
public class IpServiceImpl implements IpService {

    // IP查询API基础URL
    private static final String IP_API_BASE_URL = "https://ip9.com.cn/get";

    /**
     * 根据IP地址查询地理位置信息
     * @param ip IP地址
     * @return IP地址相关信息
     */
    @Override
    public Map<String, Object> getIpInfo(String ip) {
        try {
            // 构建请求URL
            String url = IP_API_BASE_URL;
            
            // 构建请求参数
            Map<String, Object> params = new HashMap<>();
            params.put("ip", ip);
            
            // 发送GET请求
            String response = sendGetRequest(url, params);
            
            // 解析响应
            JSONObject jsonObject = JSON.parseObject(response);
            return jsonObject.getInnerMap();
        } catch (Exception e) {
            // 处理异常
            Map<String, Object> errorMap = new HashMap<>();
            errorMap.put("ret", 500);
            errorMap.put("data", null);
            errorMap.put("qt", 0);
            errorMap.put("error", "获取IP信息失败: " + e.getMessage());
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
        
        // 设置连接超时
        connection.setConnectTimeout(30000);
        connection.setReadTimeout(15000);
        
        // 读取响应
        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"));
        StringBuilder responseBuilder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            responseBuilder.append(line);
        }
        reader.close();
        
        // 关闭连接
        connection.disconnect();
        
        return responseBuilder.toString();
    }
}
