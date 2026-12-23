package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cxx.entity.RegionAreaPO;
import com.cxx.mapper.RegionAreaMapper;
import com.cxx.service.RegionAreaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 区域服务实现类
 */
@Service
public class RegionAreaServiceImpl implements RegionAreaService {

    @Autowired
    private RegionAreaMapper regionAreaMapper;

    /**
     * 获取所有省份
     * @return 省份列表
     */
    @Override
    public List<RegionAreaPO> getProvinces() {
        try {
            QueryWrapper<RegionAreaPO> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("area_level", 1)
                    .eq("disabled", false)
                    .eq("deleted", false)
                    .orderByAsc("sort");
            List<RegionAreaPO> provinces = regionAreaMapper.selectList(queryWrapper);
            if (provinces != null && !provinces.isEmpty()) {
                return provinces;
            }
        } catch (Exception e) {
            // 数据库查询失败
            System.err.println("获取省份数据失败: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * 根据省份代码获取城市列表
     * @param provinceCode 省份代码
     * @return 城市列表
     */
    @Override
    public List<RegionAreaPO> getCitiesByProvinceCode(String provinceCode) {
        try {
            QueryWrapper<RegionAreaPO> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("area_level", 2)
                    .eq("province_code", provinceCode)
                    .eq("disabled", false)
                    .eq("deleted", false)
                    .orderByAsc("sort");
            List<RegionAreaPO> cities = regionAreaMapper.selectList(queryWrapper);
            if (cities != null && !cities.isEmpty()) {
                return cities;
            }
        } catch (Exception e) {
            // 数据库查询失败
            System.err.println("获取城市数据失败: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * 根据城市代码获取区县列表
     * @param cityCode 城市代码
     * @return 区县列表
     */
    @Override
    public List<RegionAreaPO> getDistrictsByCityCode(String cityCode) {
        try {
            QueryWrapper<RegionAreaPO> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("area_level", 3)
                    .eq("city_code", cityCode)
                    .eq("disabled", false)
                    .eq("deleted", false)
                    .orderByAsc("sort");
            List<RegionAreaPO> districts = regionAreaMapper.selectList(queryWrapper);
            if (districts != null && !districts.isEmpty()) {
                return districts;
            }
        } catch (Exception e) {
            // 数据库查询失败
            System.err.println("获取区县数据失败: " + e.getMessage());
        }
        return new ArrayList<>();
    }

    /**
     * 根据区域代码获取区域信息
     * @param areaCode 区域代码
     * @return 区域信息
     */
    @Override
    public RegionAreaPO getRegionByAreaCode(String areaCode) {
        try {
            QueryWrapper<RegionAreaPO> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("area_code", areaCode)
                    .eq("disabled", false)
                    .eq("deleted", false);
            return regionAreaMapper.selectOne(queryWrapper);
        } catch (Exception e) {
            // 数据库查询失败
            System.err.println("获取区域信息失败: " + e.getMessage());
        }
        return null;
    }
}