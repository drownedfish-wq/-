package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.Credits;
import com.cxx.entity.R;
import com.cxx.mapper.CreditsMapper;
import com.cxx.service.CreditsService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CreditsServiceImpl extends ServiceImpl<CreditsMapper, Credits> implements CreditsService {

    @Override
    public R getCreditsInfoById(Long userId) {
        LambdaQueryWrapper<Credits> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Credits::getUserId, userId);
        queryWrapper.orderByDesc(Credits::getCreateTime);
        List<Credits> credits = baseMapper.selectList(queryWrapper);
        return R.success(credits);
    }
}
