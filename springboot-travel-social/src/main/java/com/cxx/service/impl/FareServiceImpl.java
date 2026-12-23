package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.Fare;
import com.cxx.mapper.FareMapper;
import com.cxx.service.FareService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 票务业务逻辑实现类（继承 ServiceImpl 复用基础CRUD）
 */
@Service // 标记为Spring服务组件，允许自动注入
public class FareServiceImpl extends ServiceImpl<FareMapper, Fare> implements FareService {

    /**
     * 实现按城市查询车票的业务逻辑（迁移自控制器，保持条件构造一致）
     */
    @Override
    public List<Fare> getFareByCities(String departureCity, String arrivalCity) {
        // 构建查询条件（与原控制器逻辑完全一致，保证功能兼容）
        LambdaQueryWrapper<Fare> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Fare::getDepartureCity, departureCity) // 匹配出发城市
                .eq(Fare::getArrivalCity, arrivalCity)   // 匹配到达城市
                .eq(Fare::getStatus, 0)                  // 仅查询有效状态（0=有效）
                .orderByAsc(Fare::getPrice);             // 按价格升序

        // 调用 BaseMapper 的 selectList 执行查询（ServiceImpl 已注入 baseMapper）
        return baseMapper.selectList(queryWrapper);
    }
}