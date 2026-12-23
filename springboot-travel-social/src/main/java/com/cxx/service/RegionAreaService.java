package com.cxx.service;

import com.cxx.entity.RegionAreaPO;

import java.util.List;

/**
 * 区域服务接口
 */
public interface RegionAreaService {

    /**
     * 获取所有省份
     * @return 省份列表
     */
    List<RegionAreaPO> getProvinces();

    /**
     * 根据省份代码获取城市列表
     * @param provinceCode 省份代码
     * @return 城市列表
     */
    List<RegionAreaPO> getCitiesByProvinceCode(String provinceCode);

    /**
     * 根据城市代码获取区县列表
     * @param cityCode 城市代码
     * @return 区县列表
     */
    List<RegionAreaPO> getDistrictsByCityCode(String cityCode);

    /**
     * 根据区域代码获取区域信息
     * @param areaCode 区域代码
     * @return 区域信息
     */
    RegionAreaPO getRegionByAreaCode(String areaCode);
}