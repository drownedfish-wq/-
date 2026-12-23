package com.cxx.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel("修改密码实体类")
public class UpdatePasswordDTO {
    private String email;
    private String password;
    private String newPassword;
}
