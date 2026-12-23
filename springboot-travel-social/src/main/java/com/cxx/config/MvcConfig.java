package com.cxx.config;

import com.cxx.utils.LoginInterceptor;
import com.cxx.utils.RefreshTokenInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import javax.annotation.Resource;

@Configuration
public class MvcConfig implements WebMvcConfigurer {
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //Token刷新拦截器
        registry.addInterceptor(new RefreshTokenInterceptor(stringRedisTemplate)).addPathPatterns("/**").order(1);
        //登录拦截器
        registry.addInterceptor(new LoginInterceptor())
                .excludePathPatterns(
                        "/user/sendMsg",
                        "/user/**",
                        "/blog/hot",
                        "/blog/queryBlog",
                        "/blog/getBlogByKey/**",
                        "/blog/queryBlogById",
                        "/blog/getBlogUserId",
                        "/blog/queryById",
                        "/blog/queryStrategyById",
                        "/permission/**",
                        "/music/**",
                        "/delicacy/**",
                        "/comments/**",
                        "/follow/**",
                        "/upload",
                        "/prize/**",
                        "/QRCode/**",
                        "/imserver/**",
                        "/userInfo/**",
                        "/scenic/**",
                        "/video/**",
                        "/activity/**",
                        "/goods/**",
                        "/video/comments/**",
                        "/api/**",
                        "/queryAll/**",
                        "/mq/**",
                        "/groupChat/**",
                        "/vr/**",
                        "/activityApply/selectUserIsFace",
                        "/nextId/**",
                        "/getRecommend/**",
                        "/route/**",
                        "/routeOrder/**",
                        "/cart/**",
                        "/wallet/**",
                        "/insurance/**",
                        "/message/**",
                        "/bigModel/**",
                        "/order/**",
                        "/face/**",
                        "/hotel/**",
                        "/hotelOrder/**",
                        "/fare/**",
                        "/fareOrder/**",
                        "/address/**",
                        "/food/**",
                        "/foodOrder/**",
                        "/route/**",
                        "/food/detail/{id}",
                        "/fareHistory/**",
                        "/attractions/**",
                        "/local-spot/**",
                        "/doc.html",
                        "/webjars/**",
                        "/test/**",
                        "/swagger-resources/**",
                        "/favicon.ico"
                ).order(2);
    }
}
