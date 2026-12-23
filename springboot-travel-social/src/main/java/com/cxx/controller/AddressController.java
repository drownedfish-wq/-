package com.cxx.controller;

import cn.hutool.core.lang.Validator;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cxx.entity.Address;
import com.cxx.entity.R;
import com.cxx.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * &#064;Title:  AddressController
 * &#064;Author  cxx
 * &#064;Package  com.cxx.controller
 * &#064;Date  2024/5/11 12:19
 * &#064;description:用户收货地址控制器
 */
@RestController
@RequestMapping("/address")
public class AddressController {
    @Autowired
    private AddressService addressService;

    @GetMapping("/getMyAddress")
    public R getMyAddress() {
        return addressService.getMyAddress();
    }

    @GetMapping("/getAddressById/{id}")
    public R getAddressById(@PathVariable Long id) {
        final Address address = addressService.getById(id);
        return R.success(address);
    }

    @PostMapping("/add")
    public R add(@RequestBody Address address) {
        return addressService.add(address);
    }

    @PutMapping("/update")
    public R update(@RequestBody Address address) {
        final boolean mobile = Validator.isMobile(address.getPhone());
        if (!mobile) {
            return R.error("请输入正确的手机号~");
        }
        LambdaQueryWrapper<Address> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Address::getUserId, address.getUserId()).eq(Address::getIsDefault, true);
        final long count = addressService.count(queryWrapper);
        if (count > 0) {
            final Address one = addressService.getOne(new LambdaQueryWrapper<Address>().eq(Address::getUserId, address.getUserId())
                    .eq(Address::getIsDefault, true));
            addressService.update().setSql("is_default=false").eq("id", one.getId());
            return R.success();
        }
        addressService.updateById(address);
        return R.success();
    }

    @DeleteMapping("/delete")
    public R delete(Long id) {
        addressService.removeById(id);
        return R.success();
    }
}
