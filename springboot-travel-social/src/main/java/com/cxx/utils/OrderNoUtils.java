package com.cxx.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

/**
 * 订单号生成工具
 */
public class OrderNoUtils {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Random RANDOM = new Random();
    
    /**
     * 生成打车订单号
     */
    public static String generateTaxiOrderNo() {
        String prefix = "T";
        String timeStr = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String randomStr = String.format("%04d", RANDOM.nextInt(10000));
        return prefix + timeStr + randomStr;
    }
    
    /**
     * 生成支付单号
     */
    public static String generatePayNo(Integer channel) {
        String prefix = "P";
        String timeStr = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        String channelStr = channel == 1 ? "WX" : "ALI";
        String randomStr = String.format("%04d", RANDOM.nextInt(10000));
        return prefix + timeStr + channelStr + randomStr;
    }
}