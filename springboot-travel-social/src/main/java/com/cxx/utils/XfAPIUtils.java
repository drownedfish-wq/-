package com.cxx.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.ParseException;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

@Component
public class XfAPIUtils {
    private static final String TYPE = "dependent";
    @Value("${xunfei.ltp.api-key:}")
    private String apiKey;
    private static final String APPID = "0b8751b9";
    private static final String URL="https://ltpapi.xfyun.cn/v1/ke";
    public List<String> getTagList(String text){
        CloseableHttpClient httpClient = HttpClients.createDefault();
        String entityStr = null;
        CloseableHttpResponse response = null;
        try {
            // 创建POST请求对象
            HttpPost httpPost = new HttpPost(URL);
            /*
             * 添加请求参数
             */
            // 创建请求参数
            List<NameValuePair> list = new LinkedList<>();
            BasicNameValuePair param = new BasicNameValuePair("text", text);
            list.add(param);
            // 使用URL实体转换工具
            UrlEncodedFormEntity entityParam = new UrlEncodedFormEntity(list, "UTF-8");
            httpPost.setEntity(entityParam);
            /*
             * 添加请求头信息
             */
            String curTime = System.currentTimeMillis() / 1000L + "";
            String type = "{\"type\":\"" + TYPE + "\"}";
            String paramBase64 = new String(Base64.encodeBase64(type.getBytes("UTF-8")));
            String checkSum = DigestUtils.md5Hex(apiKey + curTime + paramBase64);
            httpPost.addHeader("Content-Type", "application/x-www-form-urlencoded;charset=utf-8");
            httpPost.addHeader("X-Appid", APPID);
            httpPost.addHeader("X-CurTime",curTime);
            httpPost.addHeader("X-Param",paramBase64);
            httpPost.addHeader("X-CheckSum",checkSum);
            // 执行请求
            response = httpClient.execute(httpPost);
            // 获得响应的实体对象
            HttpEntity entity = response.getEntity();
            // 使用Apache提供的工具类进行转换成字符串
            entityStr = EntityUtils.toString(entity, "UTF-8");
        } catch (ClientProtocolException e) {
            System.err.println("Http协议出现问题");
            e.printStackTrace();
        } catch (ParseException e) {
            System.err.println("解析错误");
            e.printStackTrace();
        } catch (IOException e) {
            System.err.println("IO异常");
            e.printStackTrace();
        } finally {
            // 释放连接
            if (null != response) {
                try {
                    response.close();
                    httpClient.close();
                } catch (IOException e) {
                    System.err.println("释放连接出错");
                    e.printStackTrace();
                }
            }
        }
        // 打印响应内容
        JSONObject jsonObj = JSON.parseObject(entityStr);
        JSONObject dataObj = jsonObj.getJSONObject("data");
        JSONArray keArray = dataObj.getJSONArray("ke");
        List<String> list=new ArrayList<>();
        for (int i = 0; i < keArray.size(); i++) {
            JSONObject jsonObject = keArray.getJSONObject(i);
            list.add(jsonObject.getString("word"));
        }
        return list;
    }
}
