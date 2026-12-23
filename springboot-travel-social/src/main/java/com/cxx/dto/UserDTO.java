package com.cxx.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel("用户登录实体类")
public class UserDTO {
    private Long id;
    private String username;
    private String email;
}
