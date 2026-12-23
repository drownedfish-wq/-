package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.RealNameAuthentication;
import com.cxx.entity.R;

/**
 * &#064;Title:  FaceAuthenticationSeervice
 * &#064;Author  cxx
 * &#064;Package  com.cxx.service
 * &#064;Date  2024/3/2 14:11
 * &#064;description:
 */
public interface FaceAuthenticationService extends IService<RealNameAuthentication> {
    R addFaceInfo(RealNameAuthentication realNameAuthentication);

    R selectUserIsFace();
}
