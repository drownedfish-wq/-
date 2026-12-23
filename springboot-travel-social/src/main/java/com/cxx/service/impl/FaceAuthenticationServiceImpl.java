package com.cxx.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.RealNameAuthentication;
import com.cxx.entity.R;
import com.cxx.mapper.FaceAuthenticationMapper;
import com.cxx.service.FaceAuthenticationService;
import com.cxx.utils.UserHolder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * &#064;Title:  FaceAuthenticationServiceImpl
 * &#064;Author  cxx
 * &#064;Package  com.cxx.service.impl
 * &#064;Date  2024/3/2 14:11
 * &#064;description:
 */
@Service
public class FaceAuthenticationServiceImpl extends ServiceImpl<FaceAuthenticationMapper, RealNameAuthentication> implements FaceAuthenticationService {
    @Resource
    private FaceAuthenticationMapper faceAuthenticationMapper;

    @Override
    public R selectUserIsFace() {
        Long userId = UserHolder.getUser().getId();
        LambdaQueryWrapper<RealNameAuthentication> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RealNameAuthentication::getUserId, userId);
        RealNameAuthentication realNameAuthentication = faceAuthenticationMapper.selectOne(queryWrapper);
        if (null!= realNameAuthentication) {
            return R.success(realNameAuthentication.getCreateTime());
        }
        return R.error("该用户没有进行实名认证！");
    }


    @Override
    public R addFaceInfo(RealNameAuthentication realNameAuthentication) {
        Long userId = UserHolder.getUser().getId();
        final RealNameAuthentication userInfo = RealNameAuthentication.builder()
                .userId(userId)
                .faceImage(realNameAuthentication.getFaceImage())
                .name(realNameAuthentication.getName())
                .cardImage(realNameAuthentication.getCardImage())
                .code(realNameAuthentication.getCode())
                .nation(realNameAuthentication.getNation())
                .build();
        faceAuthenticationMapper.insert(userInfo);
        return R.success();
    }
}
