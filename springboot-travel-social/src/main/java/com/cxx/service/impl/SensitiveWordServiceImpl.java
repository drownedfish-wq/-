package com.cxx.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cxx.entity.SensitiveWord;
import com.cxx.mapper.SensitiveWordMapper;
import com.cxx.service.SensitiveWordService;
import com.cxx.utils.SensitiveWordUtils;
import org.springframework.stereotype.Service;
import java.util.Set;

@Service
public class SensitiveWordServiceImpl extends ServiceImpl<SensitiveWordMapper, SensitiveWord> implements SensitiveWordService {
    @Override
    public Set<String> sensitiveWordFiltering(String text) {
        return SensitiveWordUtils.getSensitiveWord(text, 2);
    }
}
