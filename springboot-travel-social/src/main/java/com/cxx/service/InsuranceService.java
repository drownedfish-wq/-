package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.Insurance;

import java.util.List;

public interface InsuranceService extends IService<Insurance> {
    // 获取所有有效保险
    List<Insurance> getAllValidInsurances();
    
    // 根据ID获取保险
    Insurance getInsuranceById(Long id);
}