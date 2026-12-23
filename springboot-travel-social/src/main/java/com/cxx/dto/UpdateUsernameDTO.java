package com.cxx.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel("修改用户名实体类")
public class UpdateUsernameDTO {
    private Long userId;
    private String username;
}
