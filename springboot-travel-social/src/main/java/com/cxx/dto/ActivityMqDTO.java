package com.cxx.dto;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("结伴活动消息通知实体类")
public class ActivityMqDTO implements Serializable {
    private String to;
    private String subject;
    private String content;
}
