package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("food")
@ApiModel("美食实体类")

public class Food {
    private Long id;                // 美食ID
    private String name;            // 美食名称
    private String description;     // 美食描述
    private String image;           // 美食图片
    private String displayImage;    // 展示图片
    private String category;        // 分类
    private BigDecimal rating;      // 评分
    private String location;        // 位置
    private BigDecimal price;       // 价格
    private Integer status;         // 状态（0=有效，1=无效）
    private Date createTime;        // 创建时间
    private Date updateTime;        // 更新时间

}