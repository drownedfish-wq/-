package com.cxx.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cxx.entity.SensitiveWord;
import java.util.Set;

public interface SensitiveWordService extends IService<SensitiveWord> {
    Set<String> sensitiveWordFiltering(String text);
}
