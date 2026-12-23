package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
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
@ApiModel("美食订单实体类")
@TableName("food_order")
public class FoodOrder {
    @TableId(type = IdType.AUTO)
    private Long id;                // 订单ID
    private Long userId;            // 用户ID
    private Long foodId;            // 美食ID
    private String foodName;        // 美食名称
    private String foodImage;       // 美食图片
    private BigDecimal price;       // 订单价格
    private Integer status;         // 订单状态（0=未支付，1=已支付，2=已取消）
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;        // 创建时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;        // 更新时间
}