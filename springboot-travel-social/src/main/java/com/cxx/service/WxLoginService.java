package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.dto.WxLoginDTO;
import com.cxx.entity.WX_User;

public interface WxLoginService extends IService<WX_User> {
    WX_User wxLogin(WxLoginDTO wxLoginDTO) throws Exception;
}
