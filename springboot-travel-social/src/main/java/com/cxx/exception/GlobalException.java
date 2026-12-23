package com.cxx.exception;

import com.cxx.entity.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalException {
    @ExceptionHandler(RuntimeException.class)
     public R exception(Exception e){
        log.error("服务器异常!");
        e.printStackTrace();
        return R.error("服务器异常");
     }
}
