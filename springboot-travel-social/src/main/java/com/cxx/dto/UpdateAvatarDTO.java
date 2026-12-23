package com.cxx.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

@Data
@ApiModel("修改头像实体类")
public class UpdateAvatarDTO {
    private Long userId;
    private String avatar;

}
