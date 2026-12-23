package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.Credits;
import com.cxx.entity.R;

public interface CreditsService extends IService<Credits> {

    R getCreditsInfoById(Long userId);
}
