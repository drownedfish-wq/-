package com.cxx.service.impl;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.Delicacy;
import com.cxx.entity.R;
import com.cxx.mapper.DelicacyMapper;
import com.cxx.service.DelicacyService;
import com.cxx.utils.RedisConstants;
import com.cxx.vo.DelicacyVO;
import com.cxx.vo.FoodVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * &#064;Title:  DelicacyServiceImpl
 * &#064;Author  cxx
 * &#064;Package  com.cxx.service.impl
 * &#064;Date  2024/5/8 16:25
 * &#064;description:
 */
@Service
public class DelicacyServiceImpl extends ServiceImpl<DelicacyMapper, Delicacy> implements DelicacyService {
    private final StringRedisTemplate stringRedisTemplate;
    public DelicacyServiceImpl(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }
    @Override
    public R getAllProvince() {
        final String provinceJson = stringRedisTemplate.opsForValue().get(RedisConstants.DELICACY_ALLPROVINCE);
        if (StringUtils.hasText(provinceJson)) {
            final JSONArray princeList = JSONUtil.parseArray(provinceJson);
            return R.success(princeList);
        }
        final List<Delicacy> delicacies = baseMapper.selectList(null);
        final List<String> list = delicacies.stream().map(Delicacy::getProvince).collect(Collectors.toList());
        stringRedisTemplate.opsForValue().set(RedisConstants.DELICACY_ALLPROVINCE, JSONUtil.toJsonStr(list));
        return R.success(list);
    }

    @Override
    public R getDelicacyByProvince(String province) {
        if (StringUtils.hasText(province)) {
            LambdaQueryWrapper<Delicacy> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Delicacy::getProvince, province);
            List<FoodVO> list = new ArrayList<>();
            List<DelicacyVO> delicacyVOS = new ArrayList<>();
            final List<Delicacy> delicacies = baseMapper.selectList(queryWrapper);
            delicacies.forEach(item -> {
                final FoodVO foodVO = FoodVO.builder().image(item.getImageUrl()).title(item.getName()).build();
                list.add(foodVO);
            });
            final DelicacyVO delicacyVO = DelicacyVO.builder().classify(list).title(province).build();
            delicacyVOS.add(delicacyVO);
            return R.success(delicacyVOS);
        }
        return R.error("请输入美食名称~");
    }
}
