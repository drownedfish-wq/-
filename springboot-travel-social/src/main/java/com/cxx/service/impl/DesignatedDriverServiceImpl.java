package com.cxx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.DesignatedDriver;
import com.cxx.mapper.DesignatedDriverMapper;
import com.cxx.service.DesignatedDriverService;
import org.springframework.stereotype.Service;

/**
 * 代驾司机Service实现类
 */
@Service
public class DesignatedDriverServiceImpl extends ServiceImpl<DesignatedDriverMapper, DesignatedDriver> implements DesignatedDriverService {
}