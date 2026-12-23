package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.Insurance;
import com.cxx.mapper.InsuranceMapper;
import com.cxx.service.InsuranceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InsuranceServiceImpl extends ServiceImpl<InsuranceMapper, Insurance> implements InsuranceService {

    @Autowired
    private InsuranceMapper insuranceMapper;

    @Override
    public List<Insurance> getAllValidInsurances() {
        LambdaQueryWrapper<Insurance> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Insurance::getStatus, 0); // 只查询状态为0（有效）的保险
        return insuranceMapper.selectList(queryWrapper);
    }

    @Override
    public Insurance getInsuranceById(Long id) {
        return insuranceMapper.selectById(id);
    }
}