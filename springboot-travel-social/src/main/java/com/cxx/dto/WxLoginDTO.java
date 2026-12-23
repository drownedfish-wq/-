package com.cxx.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel("用户微信登录实体类")
public class WxLoginDTO {
    private String code;
}
