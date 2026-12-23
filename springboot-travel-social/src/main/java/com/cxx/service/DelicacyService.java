package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.Delicacy;
import com.cxx.entity.R;

/**
 * &#064;Title:  DelicacyService
 * &#064;Author  cxx
 * &#064;Package  com.cxx.service
 * &#064;Date  2024/5/8 16:25
 * &#064;description:
 */
public interface DelicacyService extends IService<Delicacy> {
    R getAllProvince();

    R getDelicacyByProvince(String province);
}
