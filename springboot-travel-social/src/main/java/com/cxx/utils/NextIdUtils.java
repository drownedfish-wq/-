package com.cxx.utils;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

/**
 * &#064;Title:  NextIdUtils
 * &#064;Author  cxx
 * &#064;Package  com.cxx.utils
 * &#064;Date  2024/1/17 13:26
 * &#064;description:全局唯一ID生成
 */
@Component
public class NextIdUtils {
    private final StringRedisTemplate stringRedisTemplate;
    private static final long BEGIN_TIME = 1672531200L;
    private static final int COUNT_BITS = 32;

    public NextIdUtils(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public Long nextId(String keyPrefix) {
        LocalDateTime now = LocalDateTime.now();
        long nowSecond = now.toEpochSecond(ZoneOffset.UTC);
        long timesTamp = nowSecond - BEGIN_TIME;
        String date = now.format(DateTimeFormatter.ofPattern("yyyy:MM:dd"));
        long count = stringRedisTemplate.opsForValue().increment("icr:" + keyPrefix + ":" + date);
        return timesTamp << COUNT_BITS | count;
    }
}
