package com.cxx.entity;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@ApiModel("统一结果返回实体类")
public class R {
    private Integer code;
    private String msg;
    private Object data;

    public static R success(Object data) {
        return new R(1, "success", data);
    }

    public static R success() {
        return new R(1, "success", null);
    }

    public static R error(String msg) {
        return new R(0, msg, null);
    }
}

