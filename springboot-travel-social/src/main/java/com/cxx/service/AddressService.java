package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.Address;
import com.cxx.entity.R;

/**
 * &#064;Title:  AddressService
 * &#064;Author  cxx
 * &#064;Package  com.cxx.service
 * &#064;Date  2024/5/11 12:19
 * &#064;description:
 */
public interface AddressService extends IService<Address> {
    R getMyAddress();

    R add(Address address);

    R updateDefault(Address address);
}
