package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.Driver;
import com.cxx.mapper.DriverMapper;
import com.cxx.service.DriverService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

/**
 * 司机服务实现
 */
@Service
public class DriverServiceImpl extends ServiceImpl<DriverMapper, Driver> implements DriverService {
    
    private static final Random RANDOM = new Random();
    
    @Override
    public Driver getDriverById(Long id) {
        return getById(id);
    }
    
    @Override
    public Driver assignDriver() {
        // 查询所有正常状态的司机
        LambdaQueryWrapper<Driver> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Driver::getStatus, 1);
        List<Driver> drivers = list(queryWrapper);
        
        if (drivers.isEmpty()) {
            return null;
        }
        
        // 随机选择一个司机
        int index = RANDOM.nextInt(drivers.size());
        return drivers.get(index);
    }
}