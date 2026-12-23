package com.cxx.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class MapApiUtils {
    @Value("${baidu.map.ak:}")
    private String BaiDuMapAK;
    @Value("${gaode.map.key:}")
    private String GaoDeMapAk;

    public String getLocation(String longitude, String latitude) throws IOException {
        String location = longitude + "," + latitude;
        CloseableHttpClient httpClient = HttpClients.createDefault();
        String url = "https://restapi.amap.com/v3/geocode/regeo?output=json&location=" + location + "&key=" + GaoDeMapAk + "&extensions=base";
        HttpGet httpGet = new HttpGet(url);
        CloseableHttpResponse response = httpClient.execute(httpGet);
        String json = EntityUtils.toString(response.getEntity());
        String regeocode = JSON.parseObject(json).getString("regeocode");
        JSONObject jsonObj = JSON.parseObject(regeocode);
        JSONObject jsonObject = new JSONObject(jsonObj);
        JSONObject addressDetail = jsonObject.getJSONObject("addressComponent");
        String province = addressDetail.getString("province");
        response.close();
        httpClient.close();
        return province.substring(0, province.length() - 1);
    }

    public String getAttractions(String city,String keyWord) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        String url = "https://restapi.amap.com/v3/assistant/inputtips?output=json&city=" + city + "&key=" + GaoDeMapAk + "&keywords="+keyWord+"&citylimit=true";
        HttpGet httpGet = new HttpGet(url);
        CloseableHttpResponse response = httpClient.execute(httpGet);
        String json = EntityUtils.toString(response.getEntity());
        return json;
    }
}
