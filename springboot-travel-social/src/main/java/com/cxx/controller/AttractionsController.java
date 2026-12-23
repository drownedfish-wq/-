package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Attractions;
import com.cxx.entity.R;
import com.cxx.mapper.AttractionsMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.net.URLDecoder;
import java.util.List;

@RestController
@RequestMapping("/attractions")
@Api("景点推荐")
public class AttractionsController {

   @Autowired
   private AttractionsMapper attractionsMapper;
    @GetMapping("/getAttractions/{province}")
    @ApiOperation(value = "根据省份获取相关景点",response = Attractions.class)
    public R getAttractions(@PathVariable String province){
        try {
            // 对URL编码的省份名称进行解码
            province = URLDecoder.decode(province, "UTF-8");
        } catch (Exception e) {
            return R.error("省份名称解码失败");
        }
        LambdaQueryWrapper<Attractions> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.eq(Attractions::getProvince,province);
        queryWrapper.eq(Attractions::getStatus,0);
        queryWrapper.orderByDesc(Attractions::getRate);
        List<Attractions> attractions = attractionsMapper.selectList(queryWrapper);
        return R.success(attractions);
    }

    @GetMapping("/getAttractionByName/{name}")
    @ApiOperation(value = "根据景点名称获取景点",response = Attractions.class)
    public R getAttractionByName(@PathVariable String name){
        try {
            // 对URL编码的景点名称进行解码
            name = URLDecoder.decode(name, "UTF-8");
        } catch (Exception e) {
            return R.error("景点名称解码失败");
        }
        LambdaQueryWrapper<Attractions> queryWrapper=new LambdaQueryWrapper<>();
        queryWrapper.like(Attractions::getName,name);
        queryWrapper.eq(Attractions::getStatus,0);
        queryWrapper.orderByDesc(Attractions::getRate);
        List<Attractions> attractions = attractionsMapper.selectList(queryWrapper);
        return R.success(attractions);
    }
    @GetMapping("/getAttractionsById/{attractionsId}")
    @ApiOperation(value = "根据ID获取景点详情",response = Attractions.class)
    public R getAttractionsById(@PathVariable Long attractionsId){
        Attractions attractions = attractionsMapper.selectById(attractionsId);
        return R.success(attractions);
    }
}
