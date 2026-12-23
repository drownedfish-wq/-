package com.cxx.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("订单实体类")
@TableName("checkout_order")
public class Orders {
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    private String orderNo;//订单编号
    private Long userId;
    
    // 收货人信息
    private String consigneeName;
    private String consigneePhone;
    private String consigneeAddress;
    
    private Double freight; // 运费
    private BigDecimal totalPrice; // 订单总价

    private String remark;     // 买家备注
    private String payMethod;  // 支付方式: wechat / alipay / wallet
    private Long couponId;     // 使用的优惠券ID（可为空）

    private Integer status;//订单状态(0表示待发货,1表示运输中，2表示待收货,3表示完成)
    
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date createTime; //创建时间
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    private Date updateTime; // 更新时间
    
    // 订单商品列表
    @TableField(exist = false)
    private List<OrderItem> orderItems;
}
