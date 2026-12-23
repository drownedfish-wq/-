package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.Driver;

/**
 * 司机服务
 */
public interface DriverService extends IService<Driver> {
    /**
     * 根据ID获取司机信息
     */
    Driver getDriverById(Long id);
    
    /**
     * 随机分配司机
     */
    Driver assignDriver();
}