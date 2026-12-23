package com.cxx.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel("登录实体类")
public class LoginFormDTO {
    private String email;
    private String code;
    private String password;
}
