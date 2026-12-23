package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.R;
import com.cxx.entity.Scenic;

public interface ScenicService extends IService<Scenic> {
    R getAllCity();

    R getHotCity(Long pageNum, Long pageSize);

}
