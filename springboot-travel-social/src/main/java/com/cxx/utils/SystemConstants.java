package com.cxx.utils;

public class SystemConstants {
    public static final String USER_NICK_NAME_PREFIX = "user_";
    public static final String FLOW_LIMIT_COUNTER = "flow:counter:";//限流计数器
    public static final String FLOW_LIMIT_BLOCK = "flow:block:";//限流黑名单
    public static final Integer BANNED_WAIT_TIME = 30;//封禁等待时间(s)
    public static final Integer REQUEST_COUNT = 20;//请求次数
    public static final Integer REQUEST_COUNT_TIME = 5;//几秒内请求
    public static final String FLOW_LIMIT_MESSAGE = "接口访问过于频繁，请稍后再试吧！";//限流消息提示
    public static final String CREDITS_ERROR = "亲,抽奖失败,积分不足~";//抽奖积分提示
    public static final Integer CREDITS_COUNT = 20;//抽奖积分提示
    public static final String CREDITS_DEDUCTION = "credits = credits - 20";//抽奖积分扣减
    public static final String CREDITS_ADD = "credits = credits +";//抽奖积分添加
    public static final String CREDITS_NAME = "抽奖活动";//积分记录名称
    public static final String CREDITS_COLOR_DEDUCTION= "purplered";//积分记录扣减颜色提示
    public static final String CREDITS_COLOR_ADD = "blue--dark";//积分记录添加颜色提示
    public static final String CREDITS_DEDUCTION_COUNT = "-20";//积分扣减金额
    public static final String CREDITS_DEDUCTION_ADD = "+";//积分扣减金额
    public static final String CREDITS_DEDUCTION_USERID = "user_id";//积分扣减用户
    public static final String LOTTERY_LOCK = "lottery:";//抽奖并发锁key
    public static final Integer FLOW_LIMIT_CODE = 403;
}
