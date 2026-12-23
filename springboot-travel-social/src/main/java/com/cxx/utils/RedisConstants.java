package com.cxx.utils;

public class RedisConstants {
    public static final String LOGIN_CODE_KEY = "login:code:";
    public static final String LOGIN_CODE_KEY_IP = "email:code:";
    public static final Long LOGIN_CODE_TTL = 5L;
    public static final Long EMAIL_PROTECT_CODE = 5L;
    public static final String LOGIN_USER_KEY = "login:token:";
    public static final Long LOGIN_USER_TTL = 43200L;

    public static final String lIKE_RANKING = "like:ranking:";
    public static final String ACTIVE_RANKING = "active:ranking:";
    public static final String SPEAK_RANKING = "speak:ranking:";
    public static final String DELICACY_ALLPROVINCE = "delicacy:allProvince:";

    public static final Long CACHE_SHOP_TTL = 30L;
    public static final String CACHE_SHOP_KEY = "cache:shop:";

    public static final String CACHE_CATEGORY_KEY = "cache:category:"; //缓存分类商品

    public static final String LOCK_SHOP_KEY = "lock:shop:";
    public static final Long LOCK_SHOP_TTL = 10L;

    public static final String SECKILL_STOCK_KEY = "seckill:stock:";
    public static final String BLOG_LIKED_KEY = "blog:liked:";
    public static final String FEED_KEY = "feed:";
    public static final String SHOP_GEO_KEY = "shop:geo:";
    public static final String USER_SIGN_KEY = "sign:";
}
