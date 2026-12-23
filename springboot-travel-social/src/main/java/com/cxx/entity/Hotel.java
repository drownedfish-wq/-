package com.cxx.entity;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("酒店实体类")

public class Hotel {
    private Long id;                // 酒店ID
    private String name;            // 酒店名称
    private Integer star;           // 星级（1-5）
    private String address;         // 酒店地址
    private String phone;           // 联系电话
    private String imageUrl;        // 酒店图片URL
    private BigDecimal price;       // 价格
    private String description;     // 酒店描述
    private Integer status;         // 状态（0=有效，1=无效）
    private String remark;          // 备注
    private Date createTime;        // 创建时间
    private Date updateTime;        // 更新时间

}