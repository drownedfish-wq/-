package com.cxx.controller;

import com.cxx.entity.RegionAreaPO;
import com.cxx.service.RegionAreaService;
import com.cxx.entity.R;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 区域控制器
 */
@RestController
@RequestMapping("/api/region")
@Api(tags = "区域服务")
public class RegionAreaController {

    @Autowired
    private RegionAreaService regionAreaService;

    /**
     * 获取所有省份
     * @return 省份列表
     */
    @GetMapping("/provinces")
    @ApiOperation("获取所有省份")
    public R getProvinces() {
        List<RegionAreaPO> provinces = regionAreaService.getProvinces();
        return R.success(provinces);
    }

    /**
     * 根据省份代码获取城市列表
     * @param provinceCode 省份代码
     * @return 城市列表
     */
    @GetMapping("/cities")
    @ApiOperation("根据省份代码获取城市列表")
    public R getCitiesByProvinceCode(
            @ApiParam("省份代码") @RequestParam String provinceCode) {
        List<RegionAreaPO> cities = regionAreaService.getCitiesByProvinceCode(provinceCode);
        return R.success(cities);
    }

    /**
     * 根据城市代码获取区县列表
     * @param cityCode 城市代码
     * @return 区县列表
     */
    @GetMapping("/districts")
    @ApiOperation("根据城市代码获取区县列表")
    public R getDistrictsByCityCode(
            @ApiParam("城市代码") @RequestParam String cityCode) {
        List<RegionAreaPO> districts = regionAreaService.getDistrictsByCityCode(cityCode);
        return R.success(districts);
    }

    /**
     * 根据区域代码获取区域信息
     * @param areaCode 区域代码
     * @return 区域信息
     */
    @GetMapping("/info")
    @ApiOperation("根据区域代码获取区域信息")
    public R getRegionByAreaCode(
            @ApiParam("区域代码") @RequestParam String areaCode) {
        RegionAreaPO region = regionAreaService.getRegionByAreaCode(areaCode);
        return R.success(region);
    }
}