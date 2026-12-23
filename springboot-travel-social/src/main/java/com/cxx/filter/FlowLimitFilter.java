package com.cxx.filter;

import cn.hutool.json.JSONUtil;
import com.cxx.utils.SystemConstants;
import com.cxx.vo.FlowLimitVO;
import org.springframework.data.redis.core.StringRedisTemplate;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * &#064;Title:  FlowLimitFilter
 * &#064;Author  cxx
 * &#064;Package  com.cxx.filter
 * &#064;Date  2024/12/26 18:56
 * &#064;description: 接口限流
 */
//@Component
//@Order(0)
public class FlowLimitFilter extends HttpFilter{

    private StringRedisTemplate stringRedisTemplate;

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws IOException, ServletException, ServletException {
        String address = request.getRemoteAddr();
        if (this.tryCount(address)) {
            chain.doFilter(request, response);
        } else {
            this.writeBlockMessage(response);
        }
    }

    private void writeBlockMessage(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType("application/json;charset=UTF-8");
        FlowLimitVO flowLimitVO = FlowLimitVO.builder()
                .code(SystemConstants.FLOW_LIMIT_CODE)
                .message(SystemConstants.FLOW_LIMIT_MESSAGE).build();
        response.getWriter().write(JSONUtil.toJsonStr(flowLimitVO));
    }

    private boolean tryCount(String ip) {
        synchronized (ip.intern()) {
            if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(SystemConstants.FLOW_LIMIT_BLOCK + ip))) {
                return false;
            }
            return this.FlowLimitCheck(ip);
        }
    }

    private boolean FlowLimitCheck(String ip) {
        if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(SystemConstants.FLOW_LIMIT_COUNTER + ip))) {
            Long increment = Optional.ofNullable(stringRedisTemplate.opsForValue().increment(SystemConstants.FLOW_LIMIT_COUNTER + ip)).orElse(0L);
            if (increment > SystemConstants.REQUEST_COUNT) {
                stringRedisTemplate.opsForValue().set(SystemConstants.FLOW_LIMIT_BLOCK + ip, "", SystemConstants.BANNED_WAIT_TIME, TimeUnit.SECONDS);
                return false;
            }
        } else {
            stringRedisTemplate.opsForValue().set(SystemConstants.FLOW_LIMIT_COUNTER + ip, "1", SystemConstants.REQUEST_COUNT_TIME, TimeUnit.SECONDS);
        }
        return true;
    }
}
