package com.cxx.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.R;
import com.cxx.entity.Scenic;
import com.cxx.mapper.ScenicMapper;
import com.cxx.service.ScenicService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.List;

@Service
public class ScenicServiceImpl extends ServiceImpl<ScenicMapper, Scenic> implements ScenicService {
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private ScenicMapper scenicMapper;

    @Override
    @Transactional
    public R getAllCity() {
        String key = "scenic";
        String cityJson = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(cityJson)) {
            JSONArray city = JSONUtil.parseArray(cityJson);
            return R.success(city);
        }
        List<Scenic> scenics = scenicMapper.selectList(null);
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(scenics));
        return R.success(scenics);
    }

    @Override
    public R getHotCity(Long pageNum, Long pageSize) {
        IPage<Scenic> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Scenic> lambdaQueryWrapper=new LambdaQueryWrapper<>();
        lambdaQueryWrapper.orderByDesc(Scenic::getHot);
        IPage<Scenic> scenicIPage = scenicMapper.selectPage(page, lambdaQueryWrapper);
        return R.success(scenicIPage);
    }

}
