package com.cxx.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("保险实体类")
public class Insurance {
    private Long id;                // 保险ID
    private String name;            // 保险名称
    private String description;     // 保险描述
    private BigDecimal price;       // 价格
    private Integer duration;       // 保险时长（天数）
    private String coverage;        // 保险覆盖范围
    private Integer status;         // 状态（0=有效，1=无效）

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;        // 创建时间

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;        // 更新时间
}