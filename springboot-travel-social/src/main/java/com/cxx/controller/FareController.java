package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Fare;
import com.cxx.entity.R;
import com.cxx.mapper.FareMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLDecoder;

import java.util.List;

@RestController
@RequestMapping("/fare")
@Api("票务服务")
public class FareController {

    private static final Logger logger = LoggerFactory.getLogger(FareController.class);

    @Autowired
    private FareMapper fareMapper;

    /**
     * 根据出发城市和到达城市查询可用车票
     * （参考景点接口设计：状态有效+排序+统一返回格式）
     */
    @GetMapping("/getFareByCities")
    @ApiOperation(value = "根据出发城市和到达城市查询车票", response = Fare.class)
    public R getFareByCities(
            @RequestParam("departureCity") String departureCity,  // 出发城市
            @RequestParam("arrivalCity") String arrivalCity       // 到达城市
    ) {
        logger.info("查询车票请求：出发城市={}, 到达城市={}", departureCity, arrivalCity);
        
        try {
            // 对URL编码的城市名称进行解码
            departureCity = URLDecoder.decode(departureCity, "UTF-8");
            arrivalCity = URLDecoder.decode(arrivalCity, "UTF-8");
            logger.info("解码后城市名称：出发城市={}, 到达城市={}", departureCity, arrivalCity);
        } catch (Exception e) {
            logger.error("城市名称解码失败", e);
            return R.error("城市名称解码失败");
        }
        
        // 构建查询条件（与AttractionsController风格一致）
        LambdaQueryWrapper<Fare> queryWrapper = new LambdaQueryWrapper<>();
        // 匹配出发城市
        queryWrapper.eq(Fare::getDepartureCity, departureCity);
        // 匹配到达城市
        queryWrapper.eq(Fare::getArrivalCity, arrivalCity);
        // 只查询有效状态的车票（假设0=有效，1=无效，与景点状态字段语义一致）
        queryWrapper.eq(Fare::getStatus, 0);
        // 按价格升序排序（用户优先查看低价车票，可根据需求改为降序orderByDesc）
        queryWrapper.orderByAsc(Fare::getPrice);

        // 执行查询
        List<Fare> fareList = fareMapper.selectList(queryWrapper);
        logger.info("查询结果：找到{}条车票记录", fareList.size());
        
        // 统一返回R对象（与原有接口返回格式一致）
        return R.success(fareList);
    }

}
