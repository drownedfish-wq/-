package com.cxx.controller;

import com.cxx.service.IpService;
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
 * IP查询控制器
 */
@RestController
@RequestMapping("/api/ip")
@Api(tags = "IP查询服务")
public class IpController {

    @Autowired
    private IpService ipService;

    /**
     * 根据IP地址查询地理位置信息
     * @param ip IP地址
     * @return IP地址相关信息
     */
    @GetMapping("/info")
    @ApiOperation("根据IP地址查询地理位置信息")
    public R getIpInfo(
            @ApiParam("IP地址") @RequestParam String ip) {
        Map<String, Object> data = ipService.getIpInfo(ip);
        return R.success(data);
    }
}
