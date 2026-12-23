package com.cxx.service;

import java.util.Map;

/**
 * IP查询服务接口
 */
public interface IpService {

    /**
     * 根据IP地址查询地理位置信息
     * @param ip IP地址
     * @return IP地址相关信息
     */
    Map<String, Object> getIpInfo(String ip);
}
