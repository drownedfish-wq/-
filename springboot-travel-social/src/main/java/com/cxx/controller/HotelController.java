package com.cxx.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cxx.entity.Hotel;
import com.cxx.entity.R;
import com.cxx.mapper.HotelMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/hotel")
@Api("酒店服务")
public class HotelController {

    @Autowired
    private HotelMapper hotelMapper;

    /**
     * 获取酒店列表，支持搜索和筛选
     */
    @GetMapping("/list")
    @ApiOperation(value = "获取酒店列表", response = Hotel.class)
    public R getHotelList(
            @RequestParam(value = "keyword", required = false) String keyword,  // 搜索关键词
            @RequestParam(value = "star", required = false) Integer star,       // 星级筛选
            @RequestParam(value = "sortBy", required = false) String sortBy,    // 排序方式：price_asc, price_desc, star_desc, distance_asc
            @RequestParam(value = "page", defaultValue = "1") Integer page,     // 当前页码
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize // 每页条数
    ) {
        // 构建查询条件
        LambdaQueryWrapper<Hotel> queryWrapper = new LambdaQueryWrapper<>();
        
        // 只查询有效状态的酒店
        queryWrapper.eq(Hotel::getStatus, 0);
        
        // 关键词搜索（酒店名称或地址）
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(wrapper -> {
                wrapper.like(Hotel::getName, keyword)
                       .or().like(Hotel::getAddress, keyword);
            });
        }
        
        // 星级筛选
        if (star != null) {
            queryWrapper.eq(Hotel::getStar, star);
        }
        
        // 排序
        if (sortBy != null) {
            switch (sortBy) {
                case "price_asc":
                    queryWrapper.orderByAsc(Hotel::getPrice);
                    break;
                case "price_desc":
                    queryWrapper.orderByDesc(Hotel::getPrice);
                    break;
                case "star_desc":
                    queryWrapper.orderByDesc(Hotel::getStar);
                    break;
                case "distance_asc":
                    // 实际项目中应使用真实距离排序，这里暂时按价格升序代替
                    queryWrapper.orderByAsc(Hotel::getPrice);
                    break;
                default:
                    // 默认按价格升序
                    queryWrapper.orderByAsc(Hotel::getPrice);
            }
        } else {
            // 默认按价格升序
            queryWrapper.orderByAsc(Hotel::getPrice);
        }

        // 执行分页查询
        Page<Hotel> hotelPage = new Page<>(page, pageSize);
        Page<Hotel> resultPage = hotelMapper.selectPage(hotelPage, queryWrapper);
        
        // 构建返回数据
        Map<String, Object> returnData = new HashMap<>();
        returnData.put("list", resultPage.getRecords());
        returnData.put("total", resultPage.getTotal());
        
        // 统一返回R对象
        return R.success(returnData);
    }

    /**
     * 根据ID获取酒店详情
     */
    @GetMapping("/detail/{id}")
    @ApiOperation(value = "获取酒店详情", response = Hotel.class)
    public R getHotelDetail(@PathVariable("id") Long id) {
        Hotel hotel = hotelMapper.selectById(id);
        
        // 构建返回数据，适配前端需求
        Map<String, Object> result = new HashMap<>();
        if (hotel != null) {
            result.put("id", hotel.getId());
            result.put("name", hotel.getName());
            result.put("star", hotel.getStar());
            result.put("address", hotel.getAddress());
            result.put("phone", hotel.getPhone());
            result.put("price", hotel.getPrice());
            result.put("intro", hotel.getDescription());
            result.put("status", hotel.getStatus());
            result.put("createTime", hotel.getCreateTime());
            result.put("updateTime", hotel.getUpdateTime());
            
            // 处理图片（转换为数组格式）
            if (hotel.getImageUrl() != null && !hotel.getImageUrl().isEmpty()) {
                result.put("imageUrls", hotel.getImageUrl().split(","));
            } else {
                result.put("imageUrls", new String[]{});
            }

            // 设施数据（从备注字段解析，若无则返回空列表）
            if (hotel.getRemark() != null && !hotel.getRemark().isEmpty()) {
                result.put("facilities", hotel.getRemark().split(","));
            } else {
                result.put("facilities", new String[]{});
            }

            // 经纬度（从地址字段解析或返回空）
            result.put("latitude", null);
            result.put("longitude", null);
        }
        
        return R.success(result);
    }

}