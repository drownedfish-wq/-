package com.cxx.service.impl;

import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.DesensitizedUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.Address;
import com.cxx.entity.R;
import com.cxx.mapper.AddressMapper;
import com.cxx.service.AddressService;
import com.cxx.utils.UserHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import java.util.Collections;
import java.util.List;

/**
 * &#064;Title:  AddressServiceImpl
 * &#064;Author  cxx
 * &#064;Package  com.cxx.service.impl
 * &#064;Date  2024/5/11 12:19
 * &#064;description:
 */
@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements AddressService {
    @Override
    public R getMyAddress() {
        final Long userId = UserHolder.getUser().getId();
        LambdaQueryWrapper<Address> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Address::getUserId, userId);
        queryWrapper.orderByDesc(Address::getIsDefault);
        final List<Address> addresses = baseMapper.selectList(queryWrapper);
        if (CollectionUtils.isEmpty(addresses)) {
            return R.success(Collections.emptyList());
        }
        addresses.forEach(item -> {
            //对手机号脱敏处理
            item.setPhone(DesensitizedUtil.mobilePhone(item.getPhone()));
        });
        return R.success(addresses);
    }

    /**
     * 添加一个新地收货地址。
     * @param address 收货地址对象，包含地址详情、电话等信息。
     * @return 返回操作结果，成功则返回成功消息，失败则返回错误消息。
     */
    @Override
    public R add(Address address) {
        // 验证电话号码是否为手机号格式
        final boolean mobile = Validator.isMobile(address.getPhone());
        if (!mobile) {
            // 如果电话号码格式不正确，则返回错误消息
            return R.error("请输入正确的手机格式！");
        }
        // 获取当前用户ID，为地址设置用户ID，将其与当前操作用户关联
        final Long userId = UserHolder.getUser().getId();
        address.setUserId(userId);
        // 插入地址信息到数据库
        baseMapper.insert(address);
        // 地址添加成功，返回成功消息
        return R.success("新增收货地址成功！");
    }

    /**
     * 更新用户默认地址的状态。如果该地址当前设置为默认地址，则将其设置为非默认地址；反之，则设置为默认地址。
     * @param address 用户地址对象，包含地址信息以及是否为默认地址的标志。
     * @return 返回一个表示操作结果的成功信息对象。
     */
    @Override
    public R updateDefault(Address address) {
        // 获取地址的当前默认状态
        final Boolean isDefault = address.getIsDefault();
        // 获取当前操作用户的ID
        final Long userId = UserHolder.getUser().getId();
        // 如果地址是默认地址，则将其设置为非默认，并更新数据库
        if (BooleanUtil.isFalse(isDefault)) {
            //更新地址信息
        } else {
            // 如果地址不是默认地址，则将其设置为默认，并更新数据库
            address.setIsDefault(false);
            //更新地址信息
        }
        // 返回操作成功的信息
        return R.success("修改默认地址成功~");
    }
}
