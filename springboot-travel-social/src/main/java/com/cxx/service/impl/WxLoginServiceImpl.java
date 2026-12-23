package com.cxx.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.dto.WxLoginDTO;
import com.cxx.entity.WX_User;
import com.cxx.mapper.WxUserMapper;
import com.cxx.service.WxLoginService;
import com.cxx.utils.HttpClientUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class WxLoginServiceImpl  extends ServiceImpl<WxUserMapper,WX_User> implements WxLoginService {
    private static final String WX_LOGINURL = "https://api.weixin.qq.com/sns/jscode2session";
    private static final String APPID = "wx07bda3634bf25b85";
    @Value("${wx.miniapp.secret:}")
    private String secret;

    @Autowired
    private WxUserMapper userMapper;

    @Override
    public WX_User wxLogin(WxLoginDTO wxLoginDTO) throws Exception {
        //调用微信接口服务，获得当前微信用户的openid
        Map<String, Object> map = new HashMap<>();
        map.put("appid", APPID);
        map.put("secret", secret);
        map.put("js_code", wxLoginDTO.getCode());
        map.put("grant_type", "authorization_code");
        String json = HttpClientUtils.doGet(WX_LOGINURL, map);
        JSONObject jsonObject = JSON.parseObject(json);
        String openid = jsonObject.getString("openid");
        //判断openid是否为空，如果未空，表示失败，抛异常
        if (openid == null) {
            throw new Exception("登录失败~");
        }
        //判断当前用户是否为新用户
        WX_User user = userMapper.getByOpenId(openid);
        //如果是新用户,自动完成注册
        if (user == null) {
            WX_User.builder().openId(openid).build();
            userMapper.insert(user);
        }
        //返回用户对象
        return user;
    }
}
