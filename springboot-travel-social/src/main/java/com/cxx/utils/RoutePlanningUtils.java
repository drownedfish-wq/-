package com.cxx.utils;

import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * &#064;Title:  RoutePlanningUtils
 * &#064;Author  cxx
 * &#064;Package  com.cxx.utils
 * &#064;Date  2024/3/23 10:13
 * &#064;description:路线规划工具类
 */
@Component
@Slf4j
public class RoutePlanningUtils {
    public static final String URL = "https://api.map.baidu.com/direction/v2/driving?";
    @Value("${baidu.map.ak:}")
    private String ak;
    public String getRoutePlanning(String origin, String destination) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        String url = URL + "output=json&origin=" + origin + "&destination=" + destination + "&ak=" + ak;
        HttpGet httpGet = new HttpGet(url);
        CloseableHttpResponse response = httpClient.execute(httpGet);
        String json = EntityUtils.toString(response.getEntity());
        response.close();
        httpClient.close();
        return json;
    }
}
